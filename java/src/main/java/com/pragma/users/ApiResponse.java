package com.pragma.users;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.Gson;

import java.net.HttpURLConnection;
import java.util.Map;

public final class ApiResponse {

    private static final Gson GSON = new Gson();
    private static final Map<String, String> JSON_HEADERS = Map.of("Content-Type", "application/json");

    private ApiResponse() {
    }

    public static APIGatewayV2HTTPResponse json(int status, Object body) {
        return APIGatewayV2HTTPResponse.builder()
                .withStatusCode(status)
                .withHeaders(JSON_HEADERS)
                .withBody(GSON.toJson(body))
                .build();
    }

    public static APIGatewayV2HTTPResponse error(int status, String message) {
        return json(status, Map.of("message", message));
    }

    public static APIGatewayV2HTTPResponse userNotFound() {
        return error(HttpURLConnection.HTTP_NOT_FOUND, "User not found");
    }

    public static APIGatewayV2HTTPResponse noContent() {
        return APIGatewayV2HTTPResponse.builder()
                .withStatusCode(HttpURLConnection.HTTP_NO_CONTENT)
                .build();
    }
}
