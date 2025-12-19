package com.martin.authwallet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifierQrcodeResponse {
    @JsonProperty("transactionId")
    private String transactionId;

    @JsonProperty("qrcodeImage")
    private String qrcodeImage;

    @JsonProperty("authUri")
    private String authUri;
}