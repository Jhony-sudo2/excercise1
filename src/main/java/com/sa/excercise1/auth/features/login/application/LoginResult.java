package com.sa.excercise1.auth.features.login.application;

import java.time.Instant;

public record LoginResult(String accessToken, Instant expiresAt) {}
