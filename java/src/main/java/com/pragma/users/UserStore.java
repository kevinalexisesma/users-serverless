package com.pragma.users;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.Map;

public class UserStore {

    private static final String TABLE_VARIABLE = "USERS_TABLE";
    private static final String ID = "id";
    private static final String USER_EXISTS = "attribute_exists(id)";

    private final DynamoDbClient client;
    private final String table;

    UserStore(DynamoDbClient client, String table) {
        this.client = client;
        this.table = table;
    }

    public static UserStore fromEnvironment() {
        return new UserStore(DynamoDbClient.create(), System.getenv(TABLE_VARIABLE));
    }

    public boolean update(User user) {
        Map<String, AttributeValue> item = Map.of(
                ID, AttributeValue.fromS(user.id()),
                "name", AttributeValue.fromS(user.name()),
                "email", AttributeValue.fromS(user.email()));
        return userExists(() -> client.putItem(request -> request
                .tableName(table)
                .item(item)
                .conditionExpression(USER_EXISTS)));
    }

    public boolean delete(String id) {
        return userExists(() -> client.deleteItem(request -> request
                .tableName(table)
                .key(Map.of(ID, AttributeValue.fromS(id)))
                .conditionExpression(USER_EXISTS)));
    }

    private static boolean userExists(Runnable operation) {
        try {
            operation.run();
            return true;
        } catch (ConditionalCheckFailedException _) {
            return false;
        }
    }
}
