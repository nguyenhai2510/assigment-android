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

public class AccountApiTest {
    private interface Operation<T> { void run(ApiRepository.ResultCallback<T> callback); }
    private static <T> ApiResult<T> await(Operation<T> operation) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ApiResult<T>> value = new AtomicReference<>();
        operation.run(result -> { value.set(result); latch.countDown(); });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return value.get();
    }

    @Test public void adminAccountRoutesAndBodyMatchContract() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            session.setToken("mock-admin-token");
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);

            server.enqueue(new MockResponse().setBody(
                    "[{\"maGV\":\"GV01\",\"userName\":\"teacher1\",\"vaiTro\":\"user\"}]"));
            ApiResult<List<ApiDtos.Account>> list = await(repository::getAccounts);
            assertTrue(list.isSuccess());
            assertEquals("GV01", list.data.get(0).maGV);
            RecordedRequest get = server.takeRequest();
            assertEquals("/api/TaiKhoan/danh-sach", get.getPath());
            assertEquals("Bearer mock-admin-token", get.getHeader("Authorization"));

            server.enqueue(new MockResponse().setResponseCode(201));
            assertTrue(AccountApiTest.<Void>await(cb -> repository.createAccount(
                    new ApiDtos.AccountCreateRequest("GV01", "teacher1", "example-password", "user"), cb))
                    .isSuccess());
            RecordedRequest create = server.takeRequest();
            assertEquals("POST", create.getMethod());
            assertEquals("/api/TaiKhoan/cap-tai-khoan", create.getPath());
            JsonObject body = JsonParser.parseString(create.getBody().readUtf8()).getAsJsonObject();
            assertEquals("GV01", body.get("maGV").getAsString());
            assertEquals("teacher1", body.get("userName").getAsString());
            assertEquals("example-password", body.get("passWord").getAsString());
            assertEquals("user", body.get("vaiTro").getAsString());

            server.enqueue(new MockResponse().setResponseCode(204));
            assertTrue(AccountApiTest.<Void>await(cb -> repository.revokeAccount("GV01", cb)).isSuccess());
            RecordedRequest revoke = server.takeRequest();
            assertEquals("DELETE", revoke.getMethod());
            assertEquals("/api/TaiKhoan/GV01/thu-hoi", revoke.getPath());
        }
    }

    @Test public void accountListSurfacesForbidden() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            SessionManager session = new SessionManager();
            ApiRepository repository = new ApiRepository(ApiClient.createRetrofit(
                    server.url("/").toString(), session).create(QlsvApi.class), session);
            server.enqueue(new MockResponse().setResponseCode(403));
            ApiResult<List<ApiDtos.Account>> result = await(repository::getAccounts);
            assertFalse(result.isSuccess());
            assertEquals(ApiError.Kind.FORBIDDEN, result.error.kind);
        }
    }
}
