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

public class AssignmentApiTest {
    private interface Operation<T> { void run(ApiRepository.ResultCallback<T> callback); }
    private static <T> ApiResult<T> await(Operation<T> operation) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ApiResult<T>> value = new AtomicReference<>();
        operation.run(result -> { value.set(result); latch.countDown(); });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return value.get();
    }

    @Test public void assignmentCrudUsesServerIdAndThreeRequestFields() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            ApiDtos.TeachingAssignmentRequest body = new ApiDtos.TeachingAssignmentRequest("GV1", "MH2", "L3");

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "[{\"id\":42,\"maGV\":\"GV1\",\"maMH\":\"MH2\",\"lop\":\"L3\"}]"));
            ApiResult<List<ApiDtos.TeachingAssignment>> list = await(repository::getTeachingAssignments);
            assertTrue(list.isSuccess());
            assertEquals(42, list.data.get(0).id.intValue());
            assertEquals("/api/PhanCongGD", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "{\"id\":42,\"maGV\":\"GV1\",\"maMH\":\"MH2\",\"lop\":\"L3\"}"));
            assertTrue(AssignmentApiTest.<ApiDtos.TeachingAssignment>await(cb ->
                    repository.getTeachingAssignment(42, cb)).isSuccess());
            assertEquals("/api/PhanCongGD/42", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(AssignmentApiTest.<Void>await(cb -> repository.createTeachingAssignment(body, cb)).isSuccess());
            RecordedRequest create = server.takeRequest();
            assertEquals("POST", create.getMethod());
            assertEquals("/api/PhanCongGD", create.getPath());
            assertEquals("Bearer test-token", create.getHeader("Authorization"));
            JsonObject json = JsonParser.parseString(create.getBody().readUtf8()).getAsJsonObject();
            assertEquals("GV1", json.get("maGV").getAsString());
            assertEquals("MH2", json.get("maMH").getAsString());
            assertEquals("L3", json.get("lop").getAsString());
            assertFalse(json.has("id"));

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(AssignmentApiTest.<Void>await(cb -> repository.updateTeachingAssignment(42, body, cb)).isSuccess());
            RecordedRequest update = server.takeRequest();
            assertEquals("PUT", update.getMethod());
            assertEquals("/api/PhanCongGD/42", update.getPath());

            server.enqueue(new MockResponse().setResponseCode(204));
            assertTrue(AssignmentApiTest.<Void>await(cb -> repository.deleteTeachingAssignment(42, cb)).isSuccess());
            RecordedRequest delete = server.takeRequest();
            assertEquals("DELETE", delete.getMethod());
            assertEquals("/api/PhanCongGD/42", delete.getPath());
        }
    }

    @Test public void assignmentCreateSurfacesForbidden() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(403));
            ApiResult<Void> result = await(cb -> repository.createTeachingAssignment(
                    new ApiDtos.TeachingAssignmentRequest("GV1", "MH2", "L3"), cb));
            assertFalse(result.isSuccess());
            assertEquals(ApiError.Kind.FORBIDDEN, result.error.kind);
        }
    }
}
