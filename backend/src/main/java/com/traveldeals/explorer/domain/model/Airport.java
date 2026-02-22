package com.traveldeals.explorer.domain.model;

import java.util.Locale;
import java.util.Objects;

public record Airport(String code) {

    public Airport {
        Objects.requireNonNull(code, "Airport code is required");
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != 3) {
            throw new IllegalArgumentException("Airport code must have 3 characters");
        }
        code = normalized;
    }
}
