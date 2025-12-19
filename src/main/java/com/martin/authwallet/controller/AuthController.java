package com.martin.authwallet.controller;

import com.martin.authwallet.dto.CardApplicationRequest;
import com.martin.authwallet.dto.CardApplicationResponse;
import com.martin.authwallet.dto.LoginRequest;
import com.martin.authwallet.dto.LoginResponse;
import com.martin.authwallet.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(
    origins = "http://localhost:5173",
    allowedHeaders = "*",
    methods = {RequestMethod.GET,RequestMethod.POST}
)
public class AuthController {

  private final EmployeeService employeeService;

  @PostMapping("/login")
  public Mono<ResponseEntity<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = new LoginResponse();
    response.setEmployeeNumber(request.getEmployeeNumber());
    response.setMessage("Login successful");
    return Mono.just(ResponseEntity.ok(response));
  }

  @PostMapping("/apply-card")
  public Mono<ResponseEntity<CardApplicationResponse>> applyForCard(
      @Valid @RequestBody CardApplicationRequest request
  ) {
    return employeeService.applyForCard(request)
        .map(response -> {
          if (response.getTransactionId() != null) {
            return ResponseEntity.ok(response);
          } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
          }
        })
        .onErrorResume(error -> {
          CardApplicationResponse errorResponse = new CardApplicationResponse();
          errorResponse.setMessage("Error: " + error.getMessage());
          return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
        });
  }

  @GetMapping("/credentials/{transactionId}")
  public Mono<String> getCredential(@PathVariable String transactionId) {
    log.info(transactionId);
    return employeeService.getCredentialByTransactionId(transactionId);
  }

  @PutMapping("/credential/{cid}/revoke")
  public Mono<String> revokeCredential(@PathVariable String cid) {
    return employeeService.revokeCredential(cid);
  }

  @GetMapping("/hello")
  public Mono<String> hello(){
    return Mono.just("world");
  }
}
