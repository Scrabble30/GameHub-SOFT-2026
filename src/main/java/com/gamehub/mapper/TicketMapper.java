package com.gamehub.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.gamehub.dto.CheckoutItemResponse;
import com.gamehub.dto.CheckoutRequest;
import com.gamehub.dto.TicketOfferResponse;
import com.gamehub.entity.Match;
import com.gamehub.entity.Venue;
import com.gamehub.service.CurrencyService;

@Component
public class TicketMapper {

    public TicketOfferResponse toOfferResponse(Match match, BigDecimal unitDkk, int limitPerUser) {
        Venue venue = match.getTournament().getVenue();
        return new TicketOfferResponse(
                match.getId(),
                match.getTeamA().getName(),
                match.getTeamB().getName(),
                venue.getName(),
                match.getScheduledAt(),
                venue.getCapacity(),
                unitDkk,
                limitPerUser);
    }

    public CheckoutItemResponse toReceiptResponse(
            Match match, int quantity, CurrencyService.Quote quote, CheckoutRequest request) {
        Venue venue = match.getTournament().getVenue();
        return new CheckoutItemResponse(
                quantity,
                new BigDecimal(quote.totalDkk()),
                match.getTeamA().getName(),
                match.getTeamB().getName(),
                venue.getName(),
                match.getScheduledAt(),
                request.holderName().trim(),
                request.holderAddress().trim(),
                request.holderZip().trim(),
                quote,
                true);
    }
}
