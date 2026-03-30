package com.example.medilocker.data.remote.api;

import com.example.medilocker.data.local.entity.Patient;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface PatientsApi {
    @GET("patients")
    Call<BaseApiResponse<List<Patient>>> listPatients();

    @POST("patients")
    Call<BaseApiResponse<Patient>> createPatient(@Body Patient patient);

    @GET("patients/{id}")
    Call<BaseApiResponse<Patient>> getPatient(@Path("id") String id);

    @GET("patients/search/{query}")
    Call<BaseApiResponse<List<Patient>>> searchPatients(@Path("query") String query);
}