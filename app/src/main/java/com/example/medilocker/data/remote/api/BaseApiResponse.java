package com.example.medilocker.data.remote.api;

public class BaseApiResponse<T> {
    public boolean success;
    public String message;
    public T data;
}
