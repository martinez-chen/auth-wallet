package com.martin.authwallet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class VerificationResultResponse {
    @JsonProperty("data")
    private List<CredentialData> data;

    @JsonProperty("verifyResult")
    private Boolean verifyResult;

    @JsonProperty("resultDescription")
    private String resultDescription;

    @JsonProperty("transactionId")
    private String transactionId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CredentialData {
        @JsonProperty("credentialType")
        private String credentialType;

        @JsonProperty("claims")
        private List<Claim> claims;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Claim {
        @JsonProperty("ename")
        private String ename;

        @JsonProperty("cname")
        private String cname;

        @JsonProperty("value")
        private String value;
    }
}
