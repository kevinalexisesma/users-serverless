package com.pragma.users;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;

public class DeleteUserHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final UserStore store;

    public DeleteUserHandler() {
        this(UserStore.fromEnvironment());
    }

    DeleteUserHandler(UserStore store) {
        this.store = store;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent event, Context context) {
        return store.delete(event.getPathParameters().get("id"))
                ? ApiResponse.noContent()
                : ApiResponse.userNotFound();
    }
}
