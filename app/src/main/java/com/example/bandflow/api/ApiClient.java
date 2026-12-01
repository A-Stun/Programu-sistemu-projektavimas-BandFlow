package com.example.bandflow.api;

import com.example.bandflow.session.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://10.0.2.2:8080/";

    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
                Request request = chain.request();
                String token = SessionManager.getToken();
                String path = request.url().encodedPath();
                if (token != null && !path.equals("/api/auth/login") && !path.equals("/api/auth/register")) {
                    request = request.newBuilder().header("Authorization", "Bearer " + token).build();
                }
                return chain.proceed(request);
            }).build();
            retrofit = new Retrofit.Builder().baseUrl(BASE_URL).client(client).addConverterFactory(GsonConverterFactory.create()).build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}