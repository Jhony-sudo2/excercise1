package com.sa.excercise1.auth.infrastructure.security;

import com.sa.excercise1.auth.features.login.application.exception.InvalidCredentialsException;
import com.sa.excercise1.auth.features.login.application.model.AuthenticatedAccount;
import com.sa.excercise1.auth.features.login.application.port.out.ICredentialAuthenticator;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

@Component
public class SpringCredentialAuthenticator implements ICredentialAuthenticator {
  private final AuthenticationManager authenticationManager;

  public SpringCredentialAuthenticator(AuthenticationManager authenticationManager) {
    this.authenticationManager = authenticationManager;
  }

  @Override
  public AuthenticatedAccount authenticate(String username, String password) {
    try {
      Authentication authentication =
          authenticationManager.authenticate(
              org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                  .unauthenticated(username, password));
      List<String> authorities =
          authentication.getAuthorities().stream()
              .map(authority -> authority.getAuthority())
              .toList();
      return new AuthenticatedAccount(authentication.getName(), authorities);
    } catch (AuthenticationException exception) {
      throw new InvalidCredentialsException();
    }
  }
}
