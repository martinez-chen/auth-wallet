package com.martin.authwallet.controller;

import com.martin.authwallet.dto.VerificationResultRequest;
import com.martin.authwallet.dto.VerificationResultResponse;
import com.martin.authwallet.dto.VerifierQrcodeResponse;
import com.martin.authwallet.service.VerifierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/verifier")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST})
public class VerifierController {

    private final VerifierService verifierService;

    /**
     * Generate verification QR code
     * Calls the third-party Verifier API to get transactionId, qrcodeImage, and authUri
     *
     * @return Mono containing the QR code response
     */
    @GetMapping("/qrcode")
    public Mono<ResponseEntity<VerifierQrcodeResponse>> generateQrCode() {
        log.info("Request received to generate verification QR code");

        return verifierService.generateQrCode()
                .map(response -> {
                    log.info("Successfully generated verification QR code with transactionId: {}",
                            response.getTransactionId());
                    return ResponseEntity.ok(response);
                })
                .onErrorResume(error -> {
                    log.error("Failed to generate verification QR code: {}", error.getMessage());
                    return Mono.just(ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .build());
                });
    }

    /**
     * Query verification result by transactionId
     * Calls the third-party Verifier API to check the verification status
     *
     * @param request containing the transactionId to query
     * @return Mono containing the verification result
     */
    @PostMapping("/result")
    public Mono<ResponseEntity<VerificationResultResponse>> getVerificationResult(
            @Valid @RequestBody VerificationResultRequest request) {
        log.info("Request received to query verification result for transactionId: {}",
                request.getTransactionId());

        return verifierService.getVerificationResult(request)
                .map(response -> {
                    log.info("Successfully retrieved verification result for transactionId: {}",
                            request.getTransactionId());
                    log.info(response.toString());
                    return ResponseEntity.ok(response);
                })
                .onErrorResume(error -> {
                    log.error("Failed to get verification result for transactionId {}: {}",
                            request.getTransactionId(), error.getMessage());
                    return Mono.just(ResponseEntity
                            .status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .build());
                });
    }
}
