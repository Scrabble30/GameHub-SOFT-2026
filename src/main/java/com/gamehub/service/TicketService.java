package com.gamehub.service;

import com.gamehub.dto.CheckoutItemRequest;
import com.gamehub.dto.CheckoutItemResponse;
import com.gamehub.dto.CheckoutRequest;
import com.gamehub.dto.TicketOfferResponse;
import com.gamehub.entity.Match;
import com.gamehub.entity.Venue;
import com.gamehub.enums.Currency;
import com.gamehub.enums.MatchStatus;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ExchangeRateChangedException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.mapper.TicketMapper;
import com.gamehub.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketService {

    static final int MAX_TICKETS_PER_USER = 4;

    private final CurrencyService currencyService;
    private final MatchRepository matchRepository;
    private final TicketMapper ticketMapper;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<TicketOfferResponse> getUpcomingOffers() {
        return matchRepository.findUpcomingWithVenue(LocalDateTime.now(clock)).stream()
                .map(match -> ticketMapper.toOfferResponse(
                        match, currencyService.unitDkk(), MAX_TICKETS_PER_USER))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CheckoutItemResponse> checkout(CheckoutRequest request) {
        validateCart(request.items());

        Currency currency = Currency.parse(request.currency());

        List<PricedItem> pricedItems = request.items().stream()
                .map(item -> priceItem(item, currency))
                .toList();

        return pricedItems.stream()
                .map(item -> ticketMapper.toReceiptResponse(
                        item.match(), item.quantity(), item.quote(), request))
                .toList();
    }

    private void validateCart(List<CheckoutItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessValidationException("The cart is empty.");
        }

        Set<Long> matchIds = new HashSet<>();

        for (CheckoutItemRequest item : items) {
            if (!matchIds.add(item.matchId())) {
                throw new BusinessValidationException("Each match can only appear once in the cart.");
            }
        }
    }

    private PricedItem priceItem(CheckoutItemRequest item, Currency currency) {
        Match match = matchRepository.findById(item.matchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found."));
        long available = availableTickets(match);

        validateTicketQuantity(item.quantity(), available);

        CurrencyService.Quote quote = currencyService.quote(currency, item.quantity());

        validateReviewedPrice(quote, item);

        return new PricedItem(match, item.quantity(), quote);
    }

    private long availableTickets(Match match) {
        Venue venue = match.getTournament().getVenue();
        boolean unavailable = match.getStatus() != MatchStatus.SCHEDULED
                || match.getScheduledAt() == null
                || !match.getScheduledAt().isAfter(LocalDateTime.now(clock))
                || venue == null
                || venue.getCapacity() == null;

        if (unavailable) {
            throw new ResourceConflictException("Tickets are unavailable for this match.");
        }

        return venue.getCapacity();
    }

    private void validateTicketQuantity(int quantity, long available) {
        if (quantity < 1 || quantity > MAX_TICKETS_PER_USER) {
            throw new BusinessValidationException(
                    "Choose between 1 and " + MAX_TICKETS_PER_USER + " tickets.");
        }

        if (quantity > available) {
            throw new ResourceConflictException("Not enough seats left.");
        }
    }

    private void validateReviewedPrice(CurrencyService.Quote quote, CheckoutItemRequest item) {
        if (new BigDecimal(quote.rate()).compareTo(item.reviewedRate()) != 0
                || !Objects.equals(quote.rateDate(), item.reviewedDate())
                || new BigDecimal(quote.unitDkk()).compareTo(item.reviewedUnitDkk()) != 0) {
            throw new ExchangeRateChangedException(quote);
        }
    }

    private record PricedItem(Match match, int quantity, CurrencyService.Quote quote) {
    }
}
