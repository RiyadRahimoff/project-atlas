package com.bookflow.user.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum PhonePrefix {
    PREFIX_050("050"),
    PREFIX_051("051"),
    PREFIX_055("055"),
    PREFIX_070("070"),
    PREFIX_077("077");

    private final String value;

    PhonePrefix(String value) {
        this.value = value;
    }

    public static PhonePrefix fromValue(String value) {
        return Arrays.stream(values())
                .filter(prefix -> prefix.getValue().equals(value))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid phone prefix: " + value));
    }
}