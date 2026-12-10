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

public class GradeApiTest {
    private interface Operation<T> { void run(ApiRepository.ResultCallback<T> callback); }
    private static <T> ApiResult<T> await(Operation<T> operation) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ApiResult<T>> value = new AtomicReference<>();
        operation.run(result -> { value.set(result); latch.countDown(); });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return value.get();
    }

    @Test public void gradeCrudUsesCompositeRouteAndNullableScores() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("test-token");
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            ApiDtos.GradeRequest body = new ApiDtos.GradeRequest("SV 1", "MH 2", 8.5, null);

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "[{\"maSV\":\"SV 1\",\"maMH\":\"MH 2\",\"diemLan1\":8.5,\"diemLan2\":null}]"));
            ApiResult<List<ApiDtos.Grade>> list = await(repository::getGrades);
            assertTrue(list.isSuccess());
            assertNull(list.data.get(0).diemLan2);
            assertEquals("/api/DiemThi", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(200).setBody(
                    "{\"maSV\":\"SV 1\",\"maMH\":\"MH 2\",\"diemLan1\":8.5}"));
            assertTrue(GradeApiTest.<ApiDtos.Grade>await(cb -> repository.getGrade("SV 1", "MH 2", cb)).isSuccess());
            assertEquals("/api/DiemThi/SV%201/MH%202", server.takeRequest().getPath());

            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(GradeApiTest.<Void>await(cb -> repository.createGrade(body, cb)).isSuccess());
            RecordedRequest create = server.takeRequest();
            assertEquals("POST", create.getMethod());
            assertEquals("/api/DiemThi", create.getPath());
            assertEquals("Bearer test-token", create.getHeader("Authorization"));
            JsonObject json = JsonParser.parseString(create.getBody().readUtf8()).getAsJsonObject();
            assertEquals("SV 1", json.get("maSV").getAsString());
            assertEquals("MH 2", json.get("maMH").getAsString());
            assertEquals(8.5, json.get("diemLan1").getAsDouble(), 0.001);
            assertTrue(json.has("diemLan2"));
            assertTrue(json.get("diemLan2").isJsonNull());

            server.enqueue(new MockResponse().setResponseCode(200));
            assertTrue(GradeApiTest.<Void>await(cb -> repository.updateGrade("SV 1", "MH 2", body, cb)).isSuccess());
            RecordedRequest update = server.takeRequest();
            assertEquals("PUT", update.getMethod());
            assertEquals("/api/DiemThi/SV%201/MH%202", update.getPath());

            server.enqueue(new MockResponse().setResponseCode(204));
            assertTrue(GradeApiTest.<Void>await(cb -> repository.deleteGrade("SV 1", "MH 2", cb)).isSuccess());
            RecordedRequest delete = server.takeRequest();
            assertEquals("DELETE", delete.getMethod());
            assertEquals("/api/DiemThi/SV%201/MH%202", delete.getPath());
        }
    }

    @Test public void gradeMutationReportsMissingPair() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(404));
            ApiResult<Void> result = await(cb -> repository.deleteGrade("SV1", "MH1", cb));
            assertFalse(result.isSuccess());
            assertEquals(ApiError.Kind.NOT_FOUND, result.error.kind);
        }
    }
}
