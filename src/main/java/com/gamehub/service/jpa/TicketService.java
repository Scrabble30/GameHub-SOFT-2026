package com.gamehub.service.jpa;

import com.gamehub.entity.jpa.Match;
import com.gamehub.entity.jpa.TicketOrder;
import com.gamehub.entity.jpa.Venue;
import com.gamehub.enums.MatchStatus;
import com.gamehub.enums.Currency;
import com.gamehub.service.CurrencyService;
import com.gamehub.exception.ExchangeRateChangedException;
import com.gamehub.exception.BusinessValidationException;
import com.gamehub.exception.ResourceConflictException;
import com.gamehub.exception.ResourceNotFoundException;
import com.gamehub.repository.jpa.AppUserRepository;
import com.gamehub.repository.jpa.MatchRepository;
import com.gamehub.repository.jpa.TicketOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.Objects;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class TicketService {
    public static final int LIMIT_PER_USER = 4;
    private final CurrencyService currencies;

    private final MatchRepository matches;
    private final AppUserRepository users;
    private final TicketOrderRepository orders;

    public record Offer(Long matchId, String teamA, String teamB, String venue, LocalDateTime startsAt,
                        long available, BigDecimal unitPriceDkk, int limitPerUser) {}
    public record Receipt(Long orderId, int quantity, BigDecimal totalDkk,
                          String teamA, String teamB, String venue, LocalDateTime startsAt,
                          String holderName, String holderAddress, String holderZip,
                          CurrencyService.Quote quote, boolean demo) {}

    public record CheckoutItem(Long matchId, int quantity, UUID requestId,
                               BigDecimal reviewedRate, LocalDate reviewedDate, BigDecimal reviewedUnitDkk) {}

    @Transactional(readOnly = true)
    public List<Receipt> checkout(List<CheckoutItem> items, String email, String name, String address,
                                  String zip, Currency currency) {
        if (items.isEmpty()) throw new BusinessValidationException("The cart is empty.");
        var matchIds = new HashSet<Long>();
        for (CheckoutItem item : items) {
            if (!matchIds.add(item.matchId())) {
                throw new BusinessValidationException("Each match can only appear once in the cart.");
            }
        }
        return items.stream().map(item -> buy(item.matchId(), email, item.quantity(), item.requestId(),
                name, address, zip, currency, item.reviewedRate(), item.reviewedDate(), item.reviewedUnitDkk())).toList();
    }

    @Transactional(readOnly = true)
    public List<Offer> upcoming() {
        return matches.upcomingWithVenue(LocalDateTime.now()).stream().map(match -> {
            Venue venue = match.getTournament().getVenue();
            long available = Math.max(0, venue.getCapacity() - orders.sold(match.getId()));
            return new Offer(match.getId(), match.getTeamA().getName(), match.getTeamB().getName(),
                    venue.getName(), match.getScheduledAt(), available, currencies.unitDkk(), LIMIT_PER_USER);
        }).toList();
    }

    @Transactional(readOnly = true)
    public Receipt buy(Long matchId, String email, int quantity, UUID requestId,
                       String holderName, String holderAddress, String holderZip, Currency currency,
                       BigDecimal reviewedRate, LocalDate reviewedDate, BigDecimal reviewedUnitDkk) {
        holderName = holderName.trim();
        holderAddress = holderAddress.trim();
        holderZip = holderZip.trim();
        Match match = matches.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("Match not found."));
        var user = users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        var prior = orders.findByMatch_IdAndUser_IdAndRequestId(matchId, user.getId(), requestId.toString());
        if (prior.isPresent()) {
            if (prior.get().getQuantity() != quantity
                    || !Objects.equals(prior.get().getHolderName(), holderName)
                    || !Objects.equals(prior.get().getHolderAddress(), holderAddress)
                    || !Objects.equals(prior.get().getHolderZip(), holderZip)) {
                throw new ResourceConflictException("This purchase reference already has a different quantity.");
            }
            return receipt(prior.get());
        }
        Venue venue = match.getTournament().getVenue();
        if (match.getStatus() != MatchStatus.SCHEDULED || match.getScheduledAt() == null
                || !match.getScheduledAt().isAfter(LocalDateTime.now()) || venue == null || venue.getCapacity() == null) {
            throw new ResourceConflictException("Tickets are unavailable for this match.");
        }
        long remaining = venue.getCapacity() - orders.sold(matchId);
        priceFor(quantity, remaining, orders.boughtByUser(matchId, user.getId()));
        CurrencyService.Quote quote = currencies.quote(currency, quantity);
        if (new BigDecimal(quote.rate()).compareTo(reviewedRate) != 0
                || !Objects.equals(quote.rateDate(), reviewedDate)
                || new BigDecimal(quote.unitDkk()).compareTo(reviewedUnitDkk) != 0) {
            throw new ExchangeRateChangedException(quote);
        }
        // This school demo confirms the amount without creating an order or taking payment.
        return new Receipt(null, quantity, new BigDecimal(quote.totalDkk()), match.getTeamA().getName(),
                match.getTeamB().getName(), venue.getName(), match.getScheduledAt(),
                holderName, holderAddress, holderZip, quote, true);
    }

    BigDecimal priceFor(int quantity, long seatsLeft, long alreadyBought) {
        if (quantity < 1 || quantity > LIMIT_PER_USER) {
            throw new BusinessValidationException("Choose between 1 and " + LIMIT_PER_USER + " tickets.");
        }
        if (alreadyBought + quantity > LIMIT_PER_USER) {
            throw new ResourceConflictException("Ticket limit per user reached for this match.");
        }
        if (quantity > seatsLeft) throw new ResourceConflictException("Not enough seats left.");
        return currencies.unitDkk().multiply(BigDecimal.valueOf(quantity));
    }

    private Receipt receipt(TicketOrder order) {
        Match match = order.getMatch();
        return new Receipt(order.getId(), order.getQuantity(), order.getTotalDkk(),
                match.getTeamA().getName(), match.getTeamB().getName(),
                match.getTournament().getVenue().getName(), match.getScheduledAt(),
                order.getHolderName(), order.getHolderAddress(), order.getHolderZip(), null, false);
    }
}
