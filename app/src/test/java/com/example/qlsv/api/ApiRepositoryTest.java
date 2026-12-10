package com.example.qlsv.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.qlsv.api.dto.ApiDtos;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import org.junit.Test;

public class ApiRepositoryTest {
    @Test
    public void loginBearerAndUnauthorizedLifecycle() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            QlsvApi api = ApiClient.createRetrofit(server.url("/").toString(), session)
                    .create(QlsvApi.class);
            ApiRepository repository = new ApiRepository(api, session);

            String token = testJwt("manager");
            server.enqueue(new MockResponse().setResponseCode(200)
                    .setBody("{\"message\":\"OK\",\"token\":\"" + token + "\"}"));
            ApiResult<ApiDtos.LoginResponse> login = awaitResult(
                    callback -> repository.login("demo", "secret", callback));
            assertTrue(login.isSuccess());
            assertEquals(token, session.getToken());
            assertEquals(AuthClaims.Role.MANAGER, session.getClaims().role);
            RecordedRequest loginRequest = server.takeRequest();
            assertEquals("/api/TaiKhoan/login", loginRequest.getPath());
            assertNull(loginRequest.getHeader("Authorization"));

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "[{\"maSV\":\"SV1\",\"hoTen\":\"Test\",\"ngaySinh\":\"2001-01-01\","
                            + "\"lop\":\"L1\",\"dienThoai\":\"0123\",\"email\":\"test@example.com\"}]"));
            ApiResult<List<ApiDtos.Student>> students = awaitResult(repository::getStudents);
            assertTrue(students.isSuccess());
            assertNotNull(students.data);
            assertEquals("SV1", students.data.get(0).maSV);
            assertEquals("2001-01-01", students.data.get(0).ngaySinh);
            assertEquals("Bearer " + token, server.takeRequest().getHeader("Authorization"));

            server.enqueue(new MockResponse().setResponseCode(401));
            ApiResult<List<ApiDtos.Student>> unauthorized = awaitResult(repository::getStudents);
            assertFalse(unauthorized.isSuccess());
            assertEquals(ApiError.Kind.UNAUTHORIZED, unauthorized.error.kind);
            assertEquals(401, unauthorized.error.httpStatus);
            assertNull(session.getToken());
            assertEquals("Bearer " + token, server.takeRequest().getHeader("Authorization"));
        }
    }

    @Test
    public void mapsBadRequestAndForbiddenWithoutLeakingBodies() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            QlsvApi api = ApiClient.createRetrofit(server.url("/").toString(), session)
                    .create(QlsvApi.class);
            ApiRepository repository = new ApiRepository(api, session);

            server.enqueue(new MockResponse().setResponseCode(400)
                    .setBody("{\"error\":\"Trùng mã\"}"));
            ApiResult<List<ApiDtos.Student>> badRequest = awaitResult(repository::getStudents);
            assertEquals(ApiError.Kind.BAD_REQUEST, badRequest.error.kind);
            assertEquals("Trùng mã", badRequest.error.message);
            server.takeRequest();

            server.enqueue(new MockResponse().setResponseCode(403)
                    .setBody("server internal details"));
            ApiResult<List<ApiDtos.Student>> forbidden = awaitResult(repository::getStudents);
            assertEquals(ApiError.Kind.FORBIDDEN, forbidden.error.kind);
            assertFalse(forbidden.error.message.contains("server internal details"));
            server.takeRequest();
        }
    }

    @Test
    public void changePasswordUsesAuthenticatedEndpointAndExpectedFields() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            QlsvApi api = ApiClient.createRetrofit(server.url("/").toString(), session)
                    .create(QlsvApi.class);
            ApiRepository repository = new ApiRepository(api, session);
            server.enqueue(new MockResponse().setResponseCode(200)
                    .setBody("{\"message\":\"OK\"}"));

            ApiResult<Void> result = awaitResult(
                    callback -> repository.changePassword("old-value", "new-value", callback));
            assertTrue(result.isSuccess());
            RecordedRequest request = server.takeRequest();
            assertEquals("POST", request.getMethod());
            assertEquals("/api/TaiKhoan/doi-mat-khau", request.getPath());
            assertEquals("Bearer test-token", request.getHeader("Authorization"));
            JsonObject body = JsonParser.parseString(request.getBody().readUtf8()).getAsJsonObject();
            assertEquals("old-value", body.get("oldPassword").getAsString());
            assertEquals("new-value", body.get("newPassword").getAsString());
            assertEquals("new-value", body.get("confirmPassword").getAsString());
        }
    }

    @Test
    public void studentMutationsUseContractFieldsAndMultipartFile() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(
                    ApiClient.createRetrofit(server.url("/").toString(), session).create(QlsvApi.class), session);
            ApiDtos.StudentRequest body = new ApiDtos.StudentRequest("SVTEST", "Test Student",
                    "2002-01-20", "L1", "0123456789", "student@example.com", null);
            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.createStudent(body, callback)).isSuccess());
            RecordedRequest create = server.takeRequest();
            assertEquals("POST", create.getMethod());
            assertEquals("/api/SinhVien", create.getPath());
            JsonObject json = JsonParser.parseString(create.getBody().readUtf8()).getAsJsonObject();
            assertEquals("2002-01-20", json.get("ngaySinh").getAsString());
            assertEquals("0123456789", json.get("dienThoai").getAsString());
            assertEquals("student@example.com", json.get("email").getAsString());

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.updateStudentFull("SVTEST", body, callback)).isSuccess());
            assertEquals("/api/SinhVien/SVTEST", server.takeRequest().getPath());

            MultipartBody.Part image = MultipartBody.Part.createFormData("file", "avatar.png",
                    RequestBody.create(MediaType.get("image/png"), new byte[] {1, 2, 3}));
            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.uploadStudentAvatar("SVTEST", image, callback)).isSuccess());
            RecordedRequest upload = server.takeRequest();
            assertEquals("/api/SinhVien/SVTEST/upload-avatar", upload.getPath());
            assertTrue(upload.getHeader("Content-Type").startsWith("multipart/form-data"));
            assertTrue(upload.getBody().readUtf8().contains("name=\"file\""));

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.deleteStudent("SVTEST", callback)).isSuccess());
            assertEquals("DELETE", server.takeRequest().getMethod());

            server.enqueue(new MockResponse().setResponseCode(404));
            ApiResult<ApiDtos.Student> missing = awaitResult(
                    callback -> repository.getStudent("SVTEST", callback));
            assertFalse(missing.isSuccess());
            assertEquals(ApiError.Kind.NOT_FOUND, missing.error.kind);
            assertEquals("/api/SinhVien/SVTEST", server.takeRequest().getPath());

            ApiDtos.Student existing = new ApiDtos.Student();
            existing.maSV = "SVTEST";
            existing.hoTen = "Test Student";
            existing.ngaySinh = "2002-01-20T00:00:00";
            existing.lop = "L1";
            existing.anhURI = "/uploads/svtest.jpg";
            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.updateStudent(
                    "SVTEST", new ApiDtos.StudentUpdate(existing, "0987654321", "new@example.com"),
                    callback)).isSuccess());
            RecordedRequest contactPut = server.takeRequest();
            assertEquals("PUT", contactPut.getMethod());
            assertEquals("/api/SinhVien/SVTEST", contactPut.getPath());
            JsonObject contactJson = JsonParser.parseString(contactPut.getBody().readUtf8()).getAsJsonObject();
            assertEquals("0987654321", contactJson.get("dienThoai").getAsString());
            assertEquals("new@example.com", contactJson.get("email").getAsString());
            assertEquals("2002-01-20T00:00:00", contactJson.get("ngaySinh").getAsString());
            assertEquals("/uploads/svtest.jpg", contactJson.get("anhURI").getAsString());

            server.enqueue(new MockResponse().setResponseCode(200)
                    .setBody("[{\"maLop\":\"CNTT01\",\"namNhapHoc\":2024,\"maGV\":\"GV01\"}]"));
            ApiResult<List<ApiDtos.SchoolClass>> classes = awaitResult(repository::getClasses);
            assertTrue(classes.isSuccess());
            assertNotNull(classes.data);
            assertEquals("CNTT01", classes.data.get(0).maLop);
            assertEquals("/api/Lop", server.takeRequest().getPath());
        }
    }

    @Test
    public void studentCreationSerializesOptionalContactAsNull() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(
                    ApiClient.createRetrofit(server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(201));
            ApiDtos.StudentRequest body = new ApiDtos.StudentRequest("SVEMPTY", "Test Student",
                    "2002-01-20", "L1", null, null, null);
            assertTrue(ApiRepositoryTest.<Void>awaitResult(
                    callback -> repository.createStudent(body, callback)).isSuccess());
            JsonObject json = JsonParser.parseString(server.takeRequest().getBody().readUtf8()).getAsJsonObject();
            assertTrue(json.has("dienThoai"));
            assertTrue(json.get("dienThoai").isJsonNull());
            assertTrue(json.has("email"));
            assertTrue(json.get("email").isJsonNull());
        }
    }

    @Test
    public void teacherAndClassMutationsUseExpectedPaths() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(
                    ApiClient.createRetrofit(server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.createTeacher(new ApiDtos.TeacherRequest(
                    "GVTEST", "Test Teacher", "", "ThS", "teacher@example.com", "0123456789"), callback)).isSuccess());
            RecordedRequest teacher = server.takeRequest();
            assertEquals("/api/GiaoVien", teacher.getPath());
            assertEquals("ThS", JsonParser.parseString(teacher.getBody().readUtf8())
                    .getAsJsonObject().get("hocVi").getAsString());

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.createClass(new ApiDtos.ClassCreate("LTEST", 2026), callback)).isSuccess());
            RecordedRequest schoolClass = server.takeRequest();
            assertEquals("/api/Lop", schoolClass.getPath());
            assertEquals("LTEST", JsonParser.parseString(schoolClass.getBody().readUtf8())
                    .getAsJsonObject().get("lop").getAsString());

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.assignHomeroom("LTEST",
                    new ApiDtos.HomeroomAssignment("GVTEST"), callback)).isSuccess());
            RecordedRequest assign = server.takeRequest();
            assertEquals("/api/Lop/LTEST/phan-cong-gvcn", assign.getPath());
            assertEquals("GVTEST", JsonParser.parseString(assign.getBody().readUtf8())
                    .getAsJsonObject().get("maGV").getAsString());

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(callback -> repository.deleteClass("LTEST", callback)).isSuccess());
            assertEquals("/api/Lop/LTEST", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(400)
                    .setBody("{\"error\":\"Lớp đang có sinh viên\"}"));
            ApiResult<Void> deleteBlocked = awaitResult(callback -> repository.deleteClass("LTEST", callback));
            assertFalse(deleteBlocked.isSuccess());
            assertEquals(ApiError.Kind.BAD_REQUEST, deleteBlocked.error.kind);
            assertEquals("Lớp đang có sinh viên", deleteBlocked.error.message);
            server.takeRequest();

            server.enqueue(new MockResponse().setResponseCode(404)
                    .setBody("{\"error\":\"Không tìm thấy lớp\"}"));
            ApiResult<Void> missingClass = awaitResult(callback -> repository.assignHomeroom(
                    "UNKNOWN", new ApiDtos.HomeroomAssignment("GVTEST"), callback));
            assertFalse(missingClass.isSuccess());
            assertEquals(ApiError.Kind.NOT_FOUND, missingClass.error.kind);
            assertEquals("Không tìm thấy lớp", missingClass.error.message);
            assertEquals("PUT", server.takeRequest().getMethod());
        }
    }

    @Test
    public void teacherCrudAvatarAndValidationErrorsUseContractPaths() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(
                    ApiClient.createRetrofit(server.url("/").toString(), session).create(QlsvApi.class), session);

            server.enqueue(new MockResponse().setResponseCode(200)
                    .setBody("{\"maGV\":\"GV01\",\"hoTen\":\"Nguyen Van A\",\"hocHam\":\"PGS\",\"hocVi\":\"TS\",\"email\":\"a@school.edu.vn\",\"dienThoai\":\"0912345678\"}"));
            ApiResult<ApiDtos.Teacher> detail = awaitResult(callback -> repository.getTeacher("GV01", callback));
            assertTrue(detail.isSuccess());
            assertNotNull(detail.data);
            assertEquals("PGS", detail.data.hocHam);
            assertEquals("/api/GiaoVien/GV01", server.takeRequest().getPath());

            ApiDtos.TeacherRequest updateBody = new ApiDtos.TeacherRequest(
                    "GV01", "Nguyen Van A", "GS", "TS", "a@school.edu.vn", "0912345678");
            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(
                    callback -> repository.updateTeacher("GV01", updateBody, callback)).isSuccess());
            RecordedRequest updateReq = server.takeRequest();
            assertEquals("PUT", updateReq.getMethod());
            assertEquals("/api/GiaoVien/GV01", updateReq.getPath());
            assertEquals("GS", JsonParser.parseString(updateReq.getBody().readUtf8())
                    .getAsJsonObject().get("hocHam").getAsString());

            MultipartBody.Part image = MultipartBody.Part.createFormData("file", "avatar.jpg",
                    RequestBody.create(MediaType.get("image/jpeg"), new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}));
            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(
                    callback -> repository.uploadTeacherAvatar("GV01", image, callback)).isSuccess());
            RecordedRequest uploadReq = server.takeRequest();
            assertEquals("/api/GiaoVien/GV01/upload-avatar", uploadReq.getPath());
            assertTrue(uploadReq.getHeader("Content-Type").startsWith("multipart/form-data"));
            assertTrue(uploadReq.getBody().readUtf8().contains("name=\"file\""));

            server.enqueue(new MockResponse().setResponseCode(400)
                    .setBody("{\"title\":\"One or more validation errors occurred.\",\"errors\":{\"Email\":[\"Email không đúng định dạng.\"],\"DienThoai\":[\"Số điện thoại bắt buộc.\"]}}"));
            ApiResult<Void> validationError = awaitResult(
                    callback -> repository.createTeacher(updateBody, callback));
            assertFalse(validationError.isSuccess());
            assertEquals(ApiError.Kind.BAD_REQUEST, validationError.error.kind);
            assertTrue(validationError.error.message.contains("Email không đúng định dạng."));
            assertTrue(validationError.error.message.contains("Số điện thoại bắt buộc."));
            server.takeRequest();

            server.enqueue(new MockResponse().setResponseCode(409)
                    .setBody("{\"error\":\"Mã giáo viên đã tồn tại\"}"));
            ApiResult<Void> conflictError = awaitResult(
                    callback -> repository.createTeacher(updateBody, callback));
            assertFalse(conflictError.isSuccess());
            assertEquals("Mã giáo viên đã tồn tại", conflictError.error.message);
            server.takeRequest();

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(ApiRepositoryTest.<Void>awaitResult(
                    callback -> repository.deleteTeacher("GV01", callback)).isSuccess());
            RecordedRequest deleteReq = server.takeRequest();
            assertEquals("DELETE", deleteReq.getMethod());
            assertEquals("/api/GiaoVien/GV01", deleteReq.getPath());
        }
    }

    private interface AsyncCall<T> {
        void start(ApiRepository.ResultCallback<T> callback);
    }

    private static <T> ApiResult<T> awaitResult(AsyncCall<T> call) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ApiResult<T>> result = new AtomicReference<>();
        call.start(value -> {
            result.set(value);
            latch.countDown();
        });
        assertTrue("API callback timed out", latch.await(5, TimeUnit.SECONDS));
        return result.get();
    }

    private static String testJwt(String role) {
        String json = "{\"http://schemas.microsoft.com/ws/2008/06/identity/claims/role\":\""
                + role + "\",\"exp\":4102444800}";
        return "header." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8)) + ".signature";
    }
}
