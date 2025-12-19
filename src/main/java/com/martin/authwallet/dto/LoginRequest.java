package com.martin.authwallet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

  @JsonProperty("employee_number")
  @NotBlank(message = "Employee number is required")
  private String employeeNumber;

  @NotBlank(message = "Password is required")
  private String password;
}
