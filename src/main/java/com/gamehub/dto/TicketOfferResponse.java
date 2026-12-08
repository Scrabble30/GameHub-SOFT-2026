package com.gamehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketOfferResponse(
        Long matchId,
        String teamA,
        String teamB,
        String venue,
        LocalDateTime startsAt,
        long available,
        BigDecimal unitPriceDkk,
        int limitPerUser) {
}
