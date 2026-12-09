package com.gamehub.service;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FrankfurterClient implements ExchangeRateClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final RestClient client;

    public FrankfurterClient(
            @Value("${currency.api-url:https://api.frankfurter.dev}")
            String baseUrl
    ) {
        this.client = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(createRequestFactory())
                .build();
    }

    private static JdkClientHttpRequestFactory createRequestFactory() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(TIMEOUT);

        return requestFactory;
    }

    @Override
    public List<Rate> latest() {
        return client.get()
                .uri(builder -> builder.path("/v2/rates")
                        .queryParam("base", "DKK")
                        .queryParam("quotes", "EUR,USD,GBP,SEK,NOK")
                        .queryParam("providers", "ECB")
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<Rate>>() {});
    }
}