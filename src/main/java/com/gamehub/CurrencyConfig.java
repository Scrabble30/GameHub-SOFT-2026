package com.gamehub;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CurrencyConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
