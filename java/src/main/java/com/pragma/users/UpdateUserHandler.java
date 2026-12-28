package com.pragma.users;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.net.HttpURLConnection;
import java.util.Optional;

public class UpdateUserHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private static final Gson GSON = new Gson();
    private static final String REQUIRED_FIELDS = "Name and email are required";

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent event, Context context) {
        String id = event.getPathParameters().get("id");
        return parse(event.getBody())
                .filter(UserRequest::isValid)
                .map(request -> update(id, request))
                .orElseGet(() -> ApiResponse.error(HttpURLConnection.HTTP_BAD_REQUEST, REQUIRED_FIELDS));
    }

    private static Optional<UserRequest> parse(String body) {
        try {
            return Optional.ofNullable(GSON.fromJson(body, UserRequest.class));
        } catch (JsonParseException _) {
            return Optional.empty();
        }
    }

    private static APIGatewayV2HTTPResponse update(String id, UserRequest request) {
        return UserStore.exists(id)
                ? ApiResponse.json(HttpURLConnection.HTTP_OK, new User(id, request.name(), request.email()))
                : ApiResponse.userNotFound();
    }
}
