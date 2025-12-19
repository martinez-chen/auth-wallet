package com.martin.authwallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletApiResponse {

  private String transactionId;

  private String qrCode;

  private String deepLink;
}
