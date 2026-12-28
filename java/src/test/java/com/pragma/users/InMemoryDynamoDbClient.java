package com.pragma.users;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemResponse;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemResponse;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryDynamoDbClient implements DynamoDbClient {

    private final Map<String, Map<String, AttributeValue>> items = new HashMap<>();

    InMemoryDynamoDbClient(String existingId) {
        items.put(existingId, Map.of("id", AttributeValue.fromS(existingId)));
    }

    Map<String, Map<String, AttributeValue>> items() {
        return items;
    }

    @Override
    public PutItemResponse putItem(PutItemRequest request) {
        String id = requireExisting(request.tableName(), request.conditionExpression(), request.item());
        items.put(id, request.item());
        return PutItemResponse.builder().build();
    }

    @Override
    public DeleteItemResponse deleteItem(DeleteItemRequest request) {
        items.remove(requireExisting(request.tableName(), request.conditionExpression(), request.key()));
        return DeleteItemResponse.builder().build();
    }

    private String requireExisting(String table, String condition, Map<String, AttributeValue> attributes) {
        assertEquals("users", table);
        assertEquals("attribute_exists(id)", condition);
        String id = attributes.get("id").s();
        if (!items.containsKey(id)) {
            throw ConditionalCheckFailedException.builder().build();
        }
        return id;
    }

    @Override
    public String serviceName() {
        return SERVICE_NAME;
    }

    @Override
    public void close() {
        items.clear();
    }
}
