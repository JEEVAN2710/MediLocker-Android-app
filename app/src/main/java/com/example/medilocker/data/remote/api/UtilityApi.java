package com.example.medilocker.data.remote.api;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;

public interface UtilityApi {
    @GET("health")
    Call<Map<String, String>> healthCheck();
}
