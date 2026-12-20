package com.sa.excercise1;

import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

abstract class SecurityTestProperties {
  private static final String TEST_JWT_SECRET = generateTestSecret();
  static final String TEST_ADMIN_USERNAME = "admin-test";
  static final String TEST_STUDENT_USERNAME = "student-test";
  static final String TEST_ADMIN_PASSWORD = generateTestPassword();
  static final String TEST_STUDENT_PASSWORD = generateTestPassword();

  @DynamicPropertySource
  public static void registerSecurityProperties(DynamicPropertyRegistry registry) {
    registry.add("security.jwt.secret-base64", () -> TEST_JWT_SECRET);
    registry.add("security.accounts.admin.username", () -> TEST_ADMIN_USERNAME);
    registry.add("security.accounts.admin.password", () -> TEST_ADMIN_PASSWORD);
    registry.add("security.accounts.student.username", () -> TEST_STUDENT_USERNAME);
    registry.add("security.accounts.student.password", () -> TEST_STUDENT_PASSWORD);
  }

  private static String generateTestSecret() {
    return Base64.getEncoder().encodeToString(randomBytes());
  }

  private static String generateTestPassword() {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes());
  }

  private static byte[] randomBytes() {
    byte[] keyBytes = new byte[32];
    new SecureRandom().nextBytes(keyBytes);
    return keyBytes;
  }
}
