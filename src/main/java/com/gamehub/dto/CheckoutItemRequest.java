package com.gamehub.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CheckoutItemRequest(
        @NotNull @Positive Long matchId,
        @Positive int quantity,
        @NotNull UUID requestId,
        @NotNull BigDecimal reviewedRate,
        LocalDate reviewedDate,
        @NotNull BigDecimal reviewedUnitDkk) {
}
