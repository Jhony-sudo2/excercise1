package com.sa.excercise1.auth.features.login.application.model;

import java.util.List;

public record AuthenticatedAccount(String username, List<String> authorities) {
  public AuthenticatedAccount {
    authorities = List.copyOf(authorities);
  }
}
