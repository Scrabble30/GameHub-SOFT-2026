package com.gamehub.controller.jpa;

import com.gamehub.service.jpa.TicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mysql/tickets")
@Tag(name = "MySQL")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService tickets;

    public record Purchase(@Positive int quantity, @NotNull UUID requestId) {}

    @GetMapping
    public List<TicketService.Offer> offers() {
        return tickets.upcoming();
    }

    @PostMapping("/{matchId}")
    public TicketService.Receipt buy(@PathVariable Long matchId, @Valid @RequestBody Purchase purchase,
                                     Principal user) {
        return tickets.buy(matchId, user.getName(), purchase.quantity(), purchase.requestId());
    }
}
