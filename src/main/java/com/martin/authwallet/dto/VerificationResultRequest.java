package com.martin.authwallet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationResultRequest {
    @NotBlank(message = "Transaction ID is required")
    @JsonProperty("transactionId")
    private String transactionId;
}
