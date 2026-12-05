package com.gamehub.service.jpa;

import com.gamehub.entity.jpa.Match;
import com.gamehub.entity.jpa.TicketOrder;
import com.gamehub.entity.jpa.Venue;
import com.gamehub.enums.MatchStatus;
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
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {
    public static final int LIMIT_PER_USER = 4;
    private static final BigDecimal PRICE_DKK = new BigDecimal("100.00");

    private final MatchRepository matches;
    private final AppUserRepository users;
    private final TicketOrderRepository orders;

    public record Offer(Long matchId, String teamA, String teamB, String venue, LocalDateTime startsAt,
                        long available, BigDecimal unitPriceDkk, int limitPerUser) {}
    public record Receipt(Long orderId, int quantity, BigDecimal totalDkk) {}

    @Transactional(readOnly = true)
    public List<Offer> upcoming() {
        return matches.upcomingWithVenue(LocalDateTime.now()).stream().map(match -> {
            Venue venue = match.getTournament().getVenue();
            long available = Math.max(0, venue.getCapacity() - orders.sold(match.getId()));
            return new Offer(match.getId(), match.getTeamA().getName(), match.getTeamB().getName(),
                    venue.getName(), match.getScheduledAt(), available, PRICE_DKK, LIMIT_PER_USER);
        }).toList();
    }

    @Transactional
    public Receipt buy(Long matchId, String email, int quantity, UUID requestId) {
        // Serialize purchases for the same match before reading the number of seats sold.
        Match match = matches.lockById(matchId).orElseThrow(() -> new ResourceNotFoundException("Match not found."));
        var user = users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        var prior = orders.findByMatch_IdAndUser_IdAndRequestId(matchId, user.getId(), requestId.toString());
        if (prior.isPresent()) {
            if (prior.get().getQuantity() != quantity) {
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
        BigDecimal total = priceFor(quantity, remaining, orders.boughtByUser(matchId, user.getId()));
        return receipt(orders.save(new TicketOrder(match, user, requestId.toString(), quantity, total)));
    }

    static BigDecimal priceFor(int quantity, long seatsLeft, long alreadyBought) {
        if (quantity < 1 || quantity > LIMIT_PER_USER) {
            throw new BusinessValidationException("Choose between 1 and " + LIMIT_PER_USER + " tickets.");
        }
        if (alreadyBought + quantity > LIMIT_PER_USER) {
            throw new ResourceConflictException("Ticket limit per user reached for this match.");
        }
        if (quantity > seatsLeft) throw new ResourceConflictException("Not enough seats left.");
        return PRICE_DKK.multiply(BigDecimal.valueOf(quantity));
    }

    private Receipt receipt(TicketOrder order) {
        return new Receipt(order.getId(), order.getQuantity(), order.getTotalDkk());
    }
}
