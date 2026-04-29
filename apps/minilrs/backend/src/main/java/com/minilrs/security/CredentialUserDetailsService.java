package com.minilrs.security;

import com.minilrs.entity.CredentialEntity;
import com.minilrs.service.CredentialService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CredentialUserDetailsService implements UserDetailsService {

  private final CredentialService credentialService;

  public CredentialUserDetailsService(CredentialService credentialService) {
    this.credentialService = credentialService;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    CredentialEntity credential;
    try {
      credential = credentialService.requireByName(username);
    } catch (IllegalArgumentException exception) {
      throw new UsernameNotFoundException("Credential not found.");
    }

    return User.withUsername(credential.getName())
        .password(credential.getSecretHash())
        .authorities(
            credentialService.parseScopes(credential.getScopes()).stream()
                .map(SimpleGrantedAuthority::new)
                .toList())
        .build();
  }
}
