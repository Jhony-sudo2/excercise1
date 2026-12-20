package com.sa.excercise1.auth.infrastructure.security;

import com.sa.excercise1.auth.features.login.application.model.AuthenticatedAccount;
import com.sa.excercise1.auth.features.login.application.model.IssuedAccessToken;
import com.sa.excercise1.auth.features.login.application.port.out.IAccessTokenIssuer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

@Component
public class JwtAccessTokenIssuer implements IAccessTokenIssuer {
  private final JwtEncoder jwtEncoder;
  private final String issuer;
  private final Duration expiration;
  private final Clock clock;

  public JwtAccessTokenIssuer(
      JwtEncoder jwtEncoder,
      @Value("${security.jwt.issuer}") String issuer,
      @Value("${security.jwt.expiration}") Duration expiration,
      Clock clock) {
    if (issuer.isBlank() || expiration.isZero() || expiration.isNegative()) {
      throw new IllegalArgumentException("El emisor y la expiración JWT deben ser válidos");
    }
    this.jwtEncoder = jwtEncoder;
    this.issuer = issuer;
    this.expiration = expiration;
    this.clock = clock;
  }

  @Override
  public IssuedAccessToken issue(AuthenticatedAccount account) {
    Instant issuedAt = clock.instant();
    Instant expiresAt = issuedAt.plus(expiration);
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(account.username())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .claim("authorities", account.authorities())
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    String value = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return new IssuedAccessToken(value, expiresAt);
  }
}
