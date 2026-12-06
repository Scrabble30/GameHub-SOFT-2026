package com.gamehub.controller.jpa;

import com.gamehub.enums.Currency;
import com.gamehub.service.CurrencyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mysql/currency")
@Tag(name = "Currency")
public class CurrencyController {
    private final CurrencyService currencies;

    public CurrencyController(CurrencyService currencies) {
        this.currencies = currencies;
    }

    @GetMapping("/quote")
    public CurrencyService.Quote quote(@RequestParam(defaultValue = "DKK") String currency,
                                       @RequestParam(defaultValue = "1") int quantity) {
        return currencies.quote(Currency.parse(currency), quantity);
    }
}
