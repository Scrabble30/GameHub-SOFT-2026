package com.gamehub.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotEmpty List<@Valid @NotNull CheckoutItemRequest> items,
        @NotBlank @Size(max = 150) String holderName,
        @NotBlank @Size(max = 255) String holderAddress,
        @NotBlank @Pattern(regexp = "[0-9]{4}") String holderZip,
        @NotBlank String currency) {
}
