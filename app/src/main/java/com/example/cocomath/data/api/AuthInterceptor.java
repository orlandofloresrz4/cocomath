package com.example.cocomath.data.api;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private static final String API_KEY = "cocomath-android-v1";

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        Request request = original.newBuilder()
                .header("X-API-Key", API_KEY)
                .header("X-Client", "CocoMath-Android")
                .build();
        return chain.proceed(request);
    }
}