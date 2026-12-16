package com.example.demoemptyactivity.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    public static final String BASE_URL = "http://192.168.0.10:8090/goonbank/";

    private static GoonBankApi apiService;

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static synchronized GoonBankApi getApiService() {
        if (apiService == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(getBaseUrl())
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            apiService = retrofit.create(GoonBankApi.class);
        }
        return apiService;
    }

    /** Extracts {"message": "..."} from an error body, or falls back to HTTP code. */
    public static String errorMessage(retrofit2.Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String body = response.errorBody().string();
                com.google.gson.JsonObject obj = com.google.gson.JsonParser.parseString(body).getAsJsonObject();
                if (obj.has("message")) return obj.get("message").getAsString();
                if (obj.has("title")) return obj.get("title").getAsString();
            }
        } catch (Exception ignored) {}
        return "Błąd serwera (" + response.code() + ")";
    }
}
