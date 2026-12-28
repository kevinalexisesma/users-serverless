package com.pragma.users;

public record UserRequest(String name, String email) {

    public boolean isValid() {
        return isFilled(name) && isFilled(email);
    }

    private static boolean isFilled(String value) {
        return value != null && !value.isBlank();
    }
}
