package com.example.qlsv.api;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.google.gson.GsonBuilder;

/** Shared Retrofit configuration. The session exists only in process memory. */
public final class ApiClient {
    public static final String BASE_URL = "https://nguyenminhquang-001-site1.gtempurl.com/";

    private static final SessionManager SESSION = new SessionManager();
    private static final Retrofit RETROFIT = createRetrofit(BASE_URL, SESSION);

    private ApiClient() {
    }

    public static SessionManager getSession() {
        return SESSION;
    }

    public static QlsvApi getQlsvApi() {
        return RETROFIT.create(QlsvApi.class);
    }

    /** Kept until the prototype screen is replaced by the new student flow. */
    public static ApiService getApiService() {
        return RETROFIT.create(ApiService.class);
    }

    public static Retrofit createRetrofit(String baseUrl, SessionManager session) {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    String token = session.getToken();
                    boolean isLogin = original.url().encodedPath().equals("/api/TaiKhoan/login");
                    boolean authenticated = !isLogin && token != null && !token.isEmpty();
                    Request request = authenticated
                            ? original.newBuilder().header("Authorization", "Bearer " + token).build()
                            : original;
                    Response response = chain.proceed(request);
                    if (authenticated && response.code() == 401) {
                        session.clearIfCurrent(token);
                    }
                    return response;
                })
                .build();

        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(
                        new GsonBuilder().serializeNulls().create()))
                .build();
    }
}
