package com.gamehub.controller;

import com.gamehub.dto.CheckoutItemResponse;
import com.gamehub.dto.CheckoutRequest;
import com.gamehub.dto.TicketOfferResponse;
import com.gamehub.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mysql/tickets")
@Tag(name = "Tickets", description = "GameHub resources stored in the MySQL database")
public class TicketController {
    
    private final TicketService ticketService;

    @Operation(summary = "List upcoming ticket offers")
    @GetMapping("/offers")
    public List<TicketOfferResponse> getOffers() {
        return ticketService.getUpcomingOffers();
    }

    @Operation(summary = "Complete a checkout")
    @PostMapping("/checkout")
    public List<CheckoutItemResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ticketService.checkout(request);
    }
}
