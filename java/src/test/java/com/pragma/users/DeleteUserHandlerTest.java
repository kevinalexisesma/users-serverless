package com.pragma.users;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteUserHandlerTest {

    private final InMemoryDynamoDbClient client = new InMemoryDynamoDbClient("1");
    private final DeleteUserHandler handler = new DeleteUserHandler(new UserStore(client, "users"));

    private APIGatewayV2HTTPResponse delete(String id) {
        return handler.handleRequest(APIGatewayV2HTTPEvent.builder()
                .withPathParameters(Map.of("id", id))
                .build(), null);
    }

    @Test
    void shouldReturnNoContentWhenUserExists() {
        APIGatewayV2HTTPResponse response = delete("1");

        assertEquals(204, response.getStatusCode());
        assertNull(response.getBody());
        assertTrue(client.items().isEmpty());
    }

    @Test
    void shouldBuildFromEnvironment() {
        assertNotNull(new DeleteUserHandler());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        assertEquals(404, delete("99").getStatusCode());
    }
}
