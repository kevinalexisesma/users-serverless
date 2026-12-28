package com.pragma.users;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UpdateUserHandlerTest {

    private static final String VALID_BODY = "{\"name\":\"Ana\",\"email\":\"ana@test.com\"}";

    private final InMemoryDynamoDbClient client = new InMemoryDynamoDbClient("1");
    private final UpdateUserHandler handler = new UpdateUserHandler(new UserStore(client, "users"));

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
        assertEquals(Map.of(
                "id", AttributeValue.fromS("1"),
                "name", AttributeValue.fromS("Ana"),
                "email", AttributeValue.fromS("ana@test.com")), client.items().get("1"));
    }

    @Test
    void shouldBuildFromEnvironment() {
        assertNotNull(new UpdateUserHandler());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        APIGatewayV2HTTPResponse response = update("99", VALID_BODY);

        assertEquals(404, response.getStatusCode());
        assertEquals("{\"message\":\"User not found\"}", response.getBody());
        assertFalse(client.items().containsKey("99"));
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
