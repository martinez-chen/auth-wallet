package com.martin.authwallet.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

  @Value("${wallet.api.base-url}")
  private String baseUrl;

  @Value("${wallet.api.access-token}")
  private String accessToken;

  @Value("${verifier.api.base-url}")
  private String verifierBaseUrl;

  @Value("${verifier.api.access-token}")
  private String verifierAccessToken;

  @Bean
  public WebClient walletWebClient() {
    return WebClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("Access-Token", accessToken)
        .build();
  }

  @Bean
  public WebClient verifierWebClient() {
    return WebClient.builder()
        .baseUrl(verifierBaseUrl)
        .defaultHeader("Access-Token", verifierAccessToken)
        .build();
  }
}
