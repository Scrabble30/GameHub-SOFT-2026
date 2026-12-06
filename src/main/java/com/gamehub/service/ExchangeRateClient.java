package com.gamehub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExchangeRateClient {
    record Rate(LocalDate date, String base, String quote, BigDecimal rate) {}

    List<Rate> latest();
}
