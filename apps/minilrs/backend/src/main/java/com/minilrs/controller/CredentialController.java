package com.minilrs.controller;

import com.minilrs.service.CredentialService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/credentials")
public class CredentialController {

  private final CredentialService credentialService;

  public CredentialController(CredentialService credentialService) {
    this.credentialService = credentialService;
  }

  @GetMapping
  public List<CredentialService.CredentialView> listCredentials() {
    return credentialService.listActive();
  }

  @PostMapping
  public CredentialService.CreatedCredentialView createCredential(
      @Valid @RequestBody CreateCredentialRequest request) {
    return credentialService.create(request.name(), request.scopes());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> revokeCredential(@PathVariable UUID id) {
    credentialService.revoke(id);
    return ResponseEntity.noContent().build();
  }

  public record CreateCredentialRequest(
      @NotBlank String name,
      @NotEmpty List<String> scopes) {}
}
