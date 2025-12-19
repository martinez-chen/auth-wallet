package com.martin.authwallet.service;

import com.martin.authwallet.dto.CardApplicationRequest;
import com.martin.authwallet.dto.CardApplicationResponse;
import com.martin.authwallet.dto.WalletApiRequest;
import com.martin.authwallet.dto.WalletApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

  private final WebClient walletWebClient;

  public Mono<CardApplicationResponse> applyForCard(CardApplicationRequest request) {
    WalletApiRequest walletRequest = buildWalletApiRequest(request);

    return walletWebClient.post()
        .uri("/api/qrcode/data")
        .bodyValue(walletRequest)
        .retrieve()
        .bodyToMono(WalletApiResponse.class)
        .map(walletResponse -> {
          CardApplicationResponse response = new CardApplicationResponse();
          response.setTransactionId(walletResponse.getTransactionId());
          response.setQrCode(walletResponse.getQrCode());
          response.setDeepLink(walletResponse.getDeepLink());
          response.setMessage("Card application successful");
          return response;
        })
        .onErrorResume(error -> {
          log.error("Error calling wallet API: {}", error.getMessage());
          CardApplicationResponse errorResponse = new CardApplicationResponse();
          errorResponse.setMessage("Failed to apply for card: " + error.getMessage());
          return Mono.just(errorResponse);
        });
  }

  public Mono<String> getCredentialByTransactionId(String transactionId) {
    return walletWebClient.get()
        .uri("/api/credential/nonce/{transactionId}", transactionId)
        .retrieve()
        .bodyToMono(String.class)
        .onErrorResume(error -> {
          log.error("Error getting credential: {}", error.getMessage());
          return Mono.just("{\"error\": \"Failed to get credential\"}");
        });
  }

  public Mono<String> revokeCredential(String cid) {
    return walletWebClient.put()
        .uri("/api/credential/{cid}/{action}", cid, "revocation")
        .retrieve()
        .bodyToMono(String.class)
        .onErrorResume(error -> {
          log.error("Error revoking credential: {}", error.getMessage());
          return Mono.just("{\"error\": \"Failed to revoke credential\"}");
        });
  }

  private WalletApiRequest buildWalletApiRequest(CardApplicationRequest request) {
    WalletApiRequest walletRequest = new WalletApiRequest();
    walletRequest.setVcUid("00000000_employee_id");

    String paddedEmployeeNumber = String.format("%07d", Integer.parseInt(request.getEmployeeNumber()));

    List<WalletApiRequest.Field> fields = List.of(
        new WalletApiRequest.Field("name", request.getName()),
        new WalletApiRequest.Field("employee_number", paddedEmployeeNumber),
        new WalletApiRequest.Field("department", request.getDepartment())
    );

    walletRequest.setFields(fields);
    return walletRequest;
  }
}
