package com.martin.authwallet.service;

import com.martin.authwallet.dto.VerificationResultRequest;
import com.martin.authwallet.dto.VerificationResultResponse;
import com.martin.authwallet.dto.VerifierQrcodeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VerifierService {

    private final WebClient verifierWebClient;

    @Value("${verifier.api.ref}")
    private String verifierRef;

    /**
     * Generate verification QR code by calling the third-party Verifier API
     * Generates a unique transactionId and passes it along with ref as query parameters
     *
     * @return Mono containing the QR code response with transactionId, qrcodeImage, and authUri
     */
    public Mono<VerifierQrcodeResponse> generateQrCode() {
        // Generate a unique transaction ID
        String transactionId = UUID.randomUUID().toString();

        log.info("Calling Verifier API to generate QR code with transactionId: {} and ref: {}",
                transactionId, verifierRef);

        return verifierWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/oidvp/qrcode")
                        .queryParam("ref", verifierRef)
                        .queryParam("transactionId", transactionId)
                        .build())
                .retrieve()
                .bodyToMono(VerifierQrcodeResponse.class)
                .doOnSuccess(response -> log.info("Successfully generated QR code with transactionId: {}",
                        response.getTransactionId()))
                .doOnError(error -> log.error("Error generating QR code: {}", error.getMessage()))
                .onErrorResume(error -> {
                    log.error("Failed to generate QR code", error);
                    return Mono.error(new RuntimeException("Failed to generate verification QR code", error));
                });
    }

    /**
     * Query verification result by transactionId
     *
     * @param request containing the transactionId
     * @return Mono containing the verification result
     */
    public Mono<VerificationResultResponse> getVerificationResult(VerificationResultRequest request) {
        log.info("Querying verification result for transactionId: {}", request.getTransactionId());

        return verifierWebClient
                .post()
                .uri("/api/oidvp/result")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(VerificationResultResponse.class)
                .doOnSuccess(response -> log.info("Successfully retrieved verification result for transactionId: {}",
                        request.getTransactionId()))
                .doOnError(error -> log.error("Error getting verification result for transactionId {}: {}",
                        request.getTransactionId(), error.getMessage()))
                .onErrorResume(error -> {
                    log.error("Failed to get verification result for transactionId: {}",
                            request.getTransactionId(), error);
                    return Mono.error(new RuntimeException("Failed to retrieve verification result", error));
                });
    }
}
