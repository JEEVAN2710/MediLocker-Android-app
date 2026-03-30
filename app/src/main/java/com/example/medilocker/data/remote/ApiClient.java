package com.example.medilocker.data.remote;

import android.content.Context;
import android.content.Intent;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.ui.BaseActivity;
import com.example.medilocker.util.Constants;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static volatile Retrofit retrofit;

    public static Retrofit get(Context context) {
        if (retrofit == null) {
            synchronized (ApiClient.class) {
                if (retrofit == null) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.BODY);

                    Interceptor authInterceptor = chain -> {
                        Request original = chain.request();
                        String token = SharedPrefManager.getInstance(context).getAuthToken();
                        Request.Builder builder = original.newBuilder()
                                .header("Accept", "application/json");
                        if (token != null && !token.isEmpty()) {
                            builder.header("Authorization", "Bearer " + token);
                        }
                        
                        android.util.Log.d("ApiClient", "Requesting: " + builder.build().url());
                        Response response = chain.proceed(builder.build());
                        android.util.Log.d("ApiClient", "Response received: " + response.code() + " for " + response.request().url());
                        
                        // If 401 Unauthorized, try to refresh token
                        String path = original.url().encodedPath();
                        if (response.code() == 401 && !path.contains("auth/login") && !path.contains("auth/register") && !path.contains("auth/refresh-token")) {
                            synchronized (ApiClient.class) {
                                // Check if token was already refreshed by another thread
                                String currentToken = SharedPrefManager.getInstance(context).getAuthToken();
                                if (token != null && !token.equals(currentToken)) {
                                    // Token was refreshed, retry with new token
                                    Request retryRequest = original.newBuilder()
                                            .header("Authorization", "Bearer " + currentToken)
                                            .build();
                                    response.close();
                                    return chain.proceed(retryRequest);
                                }

                                String refreshToken = SharedPrefManager.getInstance(context).getRefreshToken();
                                if (refreshToken != null) {
                                    // Try to refresh
                                    try {
                                        com.example.medilocker.data.remote.api.AuthApi authApi = retrofit.create(com.example.medilocker.data.remote.api.AuthApi.class);
                                        retrofit2.Response<com.example.medilocker.data.remote.api.AuthApi.LoginResponse> refreshResponse = 
                                                authApi.refreshToken(new com.example.medilocker.data.remote.api.AuthApi.RefreshRequest() {{
                                                    this.refreshToken = refreshToken;
                                                }}).execute();

                                        if (refreshResponse.isSuccessful() && refreshResponse.body() != null && refreshResponse.body().success) {
                                            String newToken = refreshResponse.body().data.token;
                                            String newRefreshToken = refreshResponse.body().data.refreshToken;
                                            
                                            SharedPrefManager.getInstance(context).saveAuthToken(newToken);
                                            SharedPrefManager.getInstance(context).saveRefreshToken(newRefreshToken);

                                            // Retry with new token
                                            Request retryRequest = original.newBuilder()
                                                    .header("Authorization", "Bearer " + newToken)
                                                    .build();
                                            response.close();
                                            return chain.proceed(retryRequest);
                                        }
                                    } catch (Exception e) {
                                        android.util.Log.e("ApiClient", "Token refresh failed", e);
                                    }
                                }

                                // Clear token and broadcast logout if refresh failed or no refresh token
                                SharedPrefManager.getInstance(context).clear();
                                Intent intent = new Intent(BaseActivity.ACTION_LOGOUT);
                                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
                            }
                        }
                        
                        return response;
                    };

                    OkHttpClient client = new OkHttpClient.Builder()
                            .addInterceptor(authInterceptor)
                            .addInterceptor(logging)
                            .connectTimeout(Constants.TIMEOUT, TimeUnit.SECONDS)
                            .readTimeout(Constants.TIMEOUT, TimeUnit.SECONDS)
                            .writeTimeout(Constants.TIMEOUT, TimeUnit.SECONDS)
                            .build();

                    retrofit = new Retrofit.Builder()
                            .baseUrl(Constants.BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }
}