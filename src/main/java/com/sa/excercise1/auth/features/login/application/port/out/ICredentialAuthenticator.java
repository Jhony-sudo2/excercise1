package com.sa.excercise1.auth.features.login.application.port.out;

import com.sa.excercise1.auth.features.login.application.model.AuthenticatedAccount;

public interface ICredentialAuthenticator {
  AuthenticatedAccount authenticate(String username, String password);
}
