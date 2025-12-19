package com.martin.authwallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardApplicationResponse {

  private String transactionId;

  private String qrCode;

  private String deepLink;

  private String message;
}
