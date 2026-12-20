package com.sa.excercise1.auth.features.login.application.model;

import java.time.Instant;

public record IssuedAccessToken(String value, Instant expiresAt) {}
