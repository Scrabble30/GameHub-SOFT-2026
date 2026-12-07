package com.gamehub.controller.jpa;

import com.gamehub.service.jpa.TicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.gamehub.enums.Currency;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mysql/tickets")
@Tag(name = "MySQL")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService tickets;

    public record Purchase(@Positive int quantity, @NotNull UUID requestId,
                           @NotBlank @Size(max = 150) String holderName,
                           @NotBlank @Size(max = 255) String holderAddress,
                           @NotBlank @Pattern(regexp = "[0-9]{4}") String holderZip,
                           @NotBlank String currency, @NotNull BigDecimal reviewedRate,
                           LocalDate reviewedDate, @NotNull BigDecimal reviewedUnitDkk) {}

    public record CartItem(@NotNull @Positive Long matchId, @Positive int quantity, @NotNull UUID requestId,
                           @NotNull BigDecimal reviewedRate, LocalDate reviewedDate,
                           @NotNull BigDecimal reviewedUnitDkk) {}

    public record Checkout(@NotEmpty List<@Valid @NotNull CartItem> items,
                           @NotBlank @Size(max = 150) String holderName,
                           @NotBlank @Size(max = 255) String holderAddress,
                           @NotBlank @Pattern(regexp = "[0-9]{4}") String holderZip,
                           @NotBlank String currency) {}

    @PostMapping("/checkout")
    public List<TicketService.Receipt> checkout(@Valid @RequestBody Checkout checkout, Principal user) {
        var items = checkout.items().stream().map(item -> new TicketService.CheckoutItem(
                item.matchId(), item.quantity(), item.requestId(), item.reviewedRate(),
                item.reviewedDate(), item.reviewedUnitDkk())).toList();
        return tickets.checkout(items, user.getName(), checkout.holderName(), checkout.holderAddress(),
                checkout.holderZip(), Currency.parse(checkout.currency()));
    }

    @GetMapping
    public List<TicketService.Offer> offers() {
        return tickets.upcoming();
    }

    @PostMapping("/{matchId}")
    public TicketService.Receipt buy(@PathVariable Long matchId, @Valid @RequestBody Purchase purchase,
                                     Principal user) {
        return tickets.buy(matchId, user.getName(), purchase.quantity(), purchase.requestId(),
                purchase.holderName(), purchase.holderAddress(), purchase.holderZip(),
                Currency.parse(purchase.currency()), purchase.reviewedRate(),
                purchase.reviewedDate(), purchase.reviewedUnitDkk());
    }
}
