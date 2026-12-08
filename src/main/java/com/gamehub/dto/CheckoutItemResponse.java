package com.gamehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gamehub.service.CurrencyService;

public record CheckoutItemResponse(
        int quantity,
        BigDecimal totalDkk,
        String teamA,
        String teamB,
        String venue,
        LocalDateTime startsAt,
        String holderName,
        String holderAddress,
        String holderZip,
        CurrencyService.Quote quote,
        boolean demo) {
}
