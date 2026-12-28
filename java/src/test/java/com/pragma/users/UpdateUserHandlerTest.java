package com.pragma.users;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateUserHandlerTest {

    private static final String VALID_BODY = "{\"name\":\"Ana\",\"email\":\"ana@test.com\"}";

    private final UpdateUserHandler handler = new UpdateUserHandler();

    private APIGatewayV2HTTPResponse update(String id, String body) {
        APIGatewayV2HTTPEvent event = APIGatewayV2HTTPEvent.builder()
                .withPathParameters(Map.of("id", id))
                .withBody(body)
                .build();
        return handler.handleRequest(event, null);
    }

    @Test
    void shouldReturnUpdatedUser() {
        APIGatewayV2HTTPResponse response = update("1", VALID_BODY);

        assertEquals(200, response.getStatusCode());
        assertEquals("{\"id\":\"1\",\"name\":\"Ana\",\"email\":\"ana@test.com\"}", response.getBody());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        APIGatewayV2HTTPResponse response = update("99", VALID_BODY);

        assertEquals(404, response.getStatusCode());
        assertEquals("{\"message\":\"User not found\"}", response.getBody());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "null",
            "{invalid",
            "[]",
            "{}",
            "{\"name\":\"Ana\"}",
            "{\"name\":\" \",\"email\":\"ana@test.com\"}"
    })
    void shouldReturnBadRequestWhenBodyIsInvalid(String body) {
        APIGatewayV2HTTPResponse response = update("1", body);

        assertEquals(400, response.getStatusCode());
        assertEquals("{\"message\":\"Name and email are required\"}", response.getBody());
    }
}
