package com.bookflow.user.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum PhonePrefix {

    P010("010"),
    P050("050"),
    P051("051"),
    P055("055"),
    P060("060"),
    P070("070"),
    P077("077"),
    P099("099");

    private final String value;

    PhonePrefix(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static PhonePrefix fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Phone prefix is required");
        }

        String normalized = value.trim()
                .toUpperCase()
                .replace("PREFIX_", "")
                .replace("P", "");

        return Arrays.stream(values())
                .filter(prefix -> prefix.getValue().equals(normalized))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid phone prefix: " + value)
                );
    }
}