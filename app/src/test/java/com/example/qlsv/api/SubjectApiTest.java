package com.example.qlsv.api;

import static org.junit.Assert.*;

import com.example.qlsv.api.dto.ApiDtos;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Test;

public class SubjectApiTest {
    private interface Operation<T> { void run(ApiRepository.ResultCallback<T> callback); }

    private static <T> ApiResult<T> await(Operation<T> operation) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ApiResult<T>> value = new AtomicReference<>();
        operation.run(result -> { value.set(result); latch.countDown(); });
        assertTrue("API callback timed out", latch.await(5, TimeUnit.SECONDS));
        return value.get();
    }

    @Test public void subjectCrudUsesMaMHAndRequestFields() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            ApiDtos.SubjectRequest body = new ApiDtos.SubjectRequest("MH 1", "Kiến trúc", 3);

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "[{\"maMH\":\"MH 1\",\"tenMon\":\"Kiến trúc\",\"soTinchi\":3}]"));
            ApiResult<List<ApiDtos.Subject>> list = await(repository::getSubjects);
            assertTrue(list.isSuccess());
            assertEquals(3, list.data.get(0).soTinchi.intValue());
            assertEquals("/api/MonHoc", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "{\"maMH\":\"MH 1\",\"tenMon\":\"Kiến trúc\",\"soTinchi\":3}"));
            assertTrue(SubjectApiTest.<ApiDtos.Subject>await(cb -> repository.getSubject("MH 1", cb)).isSuccess());
            assertEquals("/api/MonHoc/MH%201", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(SubjectApiTest.<Void>await(cb -> repository.createSubject(body, cb)).isSuccess());
            RecordedRequest create = server.takeRequest();
            assertEquals("POST", create.getMethod());
            assertEquals("/api/MonHoc", create.getPath());
            JsonObject json = JsonParser.parseString(create.getBody().readUtf8()).getAsJsonObject();
            assertEquals("MH 1", json.get("maMH").getAsString());
            assertEquals("Kiến trúc", json.get("tenMon").getAsString());
            assertEquals(3, json.get("soTinchi").getAsInt());
            assertEquals("Bearer test-token", create.getHeader("Authorization"));

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(SubjectApiTest.<Void>await(cb -> repository.updateSubject("MH 1", body, cb)).isSuccess());
            RecordedRequest update = server.takeRequest();
            assertEquals("PUT", update.getMethod());
            assertEquals("/api/MonHoc/MH%201", update.getPath());

            server.enqueue(new MockResponse().setResponseCode(204));
            assertTrue(SubjectApiTest.<Void>await(cb -> repository.deleteSubject("MH 1", cb)).isSuccess());
            RecordedRequest delete = server.takeRequest();
            assertEquals("DELETE", delete.getMethod());
            assertEquals("/api/MonHoc/MH%201", delete.getPath());
        }
    }

    @Test public void subjectMutationSurfacesServerValidation() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(400).setBody("{\"error\":\"Trùng mã\"}"));
            ApiResult<Void> result = await(cb -> repository.createSubject(
                    new ApiDtos.SubjectRequest("MH1", "Tên", 2), cb));
            assertFalse(result.isSuccess());
            assertEquals(ApiError.Kind.BAD_REQUEST, result.error.kind);
            assertEquals("Trùng mã", result.error.message);
        }
    }
}
