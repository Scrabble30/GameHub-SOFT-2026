package com.gamehub.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class FrankfurterClient implements ExchangeRateClient {
    private final RestClient client;

    public FrankfurterClient(@Value("${currency.api-url:https://api.frankfurter.dev}") String baseUrl) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(http);
        requests.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(requests).build();
    }

    @Override
    public List<Rate> latest() {
        return client.get()
                .uri(builder -> builder.path("/v2/rates")
                        .queryParam("base", "DKK")
                        .queryParam("quotes", "EUR,USD,GBP,SEK,NOK")
                        .queryParam("providers", "ECB")
                        .build())
                .retrieve().body(new ParameterizedTypeReference<List<Rate>>() {});
    }
}
