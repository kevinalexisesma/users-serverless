package com.pragma.users;

import java.util.List;

public final class UserStore {

    private static final List<User> USERS = List.of(
            new User("1", "Ana Lopez", "ana@example.com"),
            new User("2", "Luis Perez", "luis@example.com"),
            new User("3", "Marta Ruiz", "marta@example.com"));

    private UserStore() {
    }

    public static boolean exists(String id) {
        return USERS.stream().anyMatch(user -> user.id().equals(id));
    }
}
