package com.sa.excercise1.auth.features.login.application.port.out;

import com.sa.excercise1.auth.features.login.application.model.AuthenticatedAccount;
import com.sa.excercise1.auth.features.login.application.model.IssuedAccessToken;

public interface IAccessTokenIssuer {
  IssuedAccessToken issue(AuthenticatedAccount account);
}
