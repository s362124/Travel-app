package com.traveldeals.explorer.domain.model;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public record Price(BigDecimal amount, String currency) {

    public Price {
        Objects.requireNonNull(amount, "Amount is required");
        Objects.requireNonNull(currency, "Currency is required");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Price amount cannot be negative");
        }
        currency = currency.trim().toUpperCase(Locale.ROOT);
    }
}
