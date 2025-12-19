package com.martin.authwallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletApiRequest {

  private String vcUid;

  private List<Field> fields;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Field {
    private String ename;
    private String content;
  }
}
