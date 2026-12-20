package com.sa.excercise1.auth.features.login.application;

import com.sa.excercise1.auth.features.login.application.model.AuthenticatedAccount;
import com.sa.excercise1.auth.features.login.application.model.IssuedAccessToken;
import com.sa.excercise1.auth.features.login.application.port.out.IAccessTokenIssuer;
import com.sa.excercise1.auth.features.login.application.port.out.ICredentialAuthenticator;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {
  private final ICredentialAuthenticator credentialAuthenticator;
  private final IAccessTokenIssuer accessTokenIssuer;

  public LoginUseCase(
      ICredentialAuthenticator credentialAuthenticator, IAccessTokenIssuer accessTokenIssuer) {
    this.credentialAuthenticator = credentialAuthenticator;
    this.accessTokenIssuer = accessTokenIssuer;
  }

  public LoginResult execute(LoginCommand command) {
    AuthenticatedAccount account =
        credentialAuthenticator.authenticate(command.username(), command.password());
    IssuedAccessToken token = accessTokenIssuer.issue(account);
    return new LoginResult(token.value(), token.expiresAt());
  }
}
