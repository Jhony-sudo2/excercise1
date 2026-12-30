package com.sa.excercise1.shared.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import tools.jackson.databind.json.JsonMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class SecurityConfiguration {
  @Bean
  Clock securityClock() {
    return Clock.systemUTC();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService userDetailsService(
      PasswordEncoder passwordEncoder,
      @Value("${security.accounts.admin.username}") String adminUsername,
      @Value("${security.accounts.admin.password}") String adminPassword,
      @Value("${security.accounts.student.username}") String studentUsername,
      @Value("${security.accounts.student.password}") String studentPassword) {
    if (adminUsername.isBlank()
        || adminPassword.isBlank()
        || studentUsername.isBlank()
        || studentPassword.isBlank()) {
      throw new IllegalStateException("Las cuentas iniciales requieren usuario y contraseña");
    }
    if (adminUsername.equals(studentUsername)) {
      throw new IllegalStateException("Las cuentas iniciales deben tener usuarios distintos");
    }
    UserDetails administrator =
        User.withUsername(adminUsername)
            .password(passwordEncoder.encode(adminPassword))
            .authorities(
                "ROLE_ADMIN",
                "students:write",
                "courses:write",
                "courses:read",
                "enrollments:write",
                "enrollments:read")
            .build();
    UserDetails student =
        User.withUsername(studentUsername)
            .password(passwordEncoder.encode(studentPassword))
            .authorities("ROLE_STUDENT", "courses:read", "enrollments:read")
            .build();
    return new InMemoryUserDetailsManager(administrator, student);
  }

  @Bean
  AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
      PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder);
    return new ProviderManager(provider);
  }

  @Bean
  SecretKey jwtSigningKey(@Value("${security.jwt.secret-base64}") String encodedSecret) {
    byte[] keyBytes;
    try {
      keyBytes = Base64.getDecoder().decode(encodedSecret);
    } catch (IllegalArgumentException exception) {
      throw new IllegalStateException("JWT_SECRET_BASE64 debe ser una clave Base64 válida", exception);
    }
    if (keyBytes.length < 32) {
      throw new IllegalStateException("JWT_SECRET_BASE64 debe contener al menos 32 bytes");
    }
    return new SecretKeySpec(keyBytes, "HmacSHA256");
  }

  @Bean
  JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
    OctetSequenceKey jwk =
        new OctetSequenceKey.Builder(jwtSigningKey)
            .algorithm(JWSAlgorithm.HS256)
            .build();
    JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
    return new NimbusJwtEncoder(jwkSource);
  }

  @Bean
  JwtDecoder jwtDecoder(SecretKey jwtSigningKey, @Value("${security.jwt.issuer}") String issuer) {
    NimbusJwtDecoder decoder =
        NimbusJwtDecoder.withSecretKey(jwtSigningKey)
            .macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256)
            .build();
    decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
    return decoder;
  }

  @Bean
  JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
    authoritiesConverter.setAuthoritiesClaimName("authorities");
    authoritiesConverter.setAuthorityPrefix("");
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
    return converter;
  }

  @Bean
  AuthenticationEntryPoint problemAuthenticationEntryPoint(JsonMapper objectMapper) {
    return (request, response, exception) ->
        writeProblem(
            objectMapper,
            request,
            response,
            HttpStatus.UNAUTHORIZED,
            "No autenticado",
            "Se requiere un token Bearer válido");
  }

  @Bean
  AccessDeniedHandler problemAccessDeniedHandler(JsonMapper objectMapper) {
    return (request, response, exception) ->
        writeProblem(
            objectMapper,
            request,
            response,
            HttpStatus.FORBIDDEN,
            "Acceso denegado",
            "El token no tiene el permiso requerido");
  }

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      JwtAuthenticationConverter jwtAuthenticationConverter,
      AuthenticationEntryPoint problemAuthenticationEntryPoint,
      AccessDeniedHandler problemAccessDeniedHandler)
      throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            authorization ->
                authorization
                    .requestMatchers(HttpMethod.POST, "/api/auth/login")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/actuator/health")
                    .permitAll()
                    .requestMatchers("/actuator/**")
                    .denyAll()
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/students")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/api/courses")
                    .hasAuthority("courses:write")
                    .requestMatchers(HttpMethod.POST, "/api/students/*/courses")
                    .hasAuthority("enrollments:write")
                    .requestMatchers(HttpMethod.GET, "/api/students/*/courses")
                    .hasAuthority("enrollments:read")
                    .requestMatchers(HttpMethod.GET, "/api/courses/*/students")
                    .hasAuthority("courses:read")
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            exceptions ->
                exceptions
                    .authenticationEntryPoint(problemAuthenticationEntryPoint)
                    .accessDeniedHandler(problemAccessDeniedHandler))
        .oauth2ResourceServer(
            resourceServer ->
                resourceServer.jwt(
                    jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                    .authenticationEntryPoint(problemAuthenticationEntryPoint)
                    .accessDeniedHandler(problemAccessDeniedHandler));
    return http.build();
  }

  private static void writeProblem(
      JsonMapper objectMapper,
      HttpServletRequest request,
      HttpServletResponse response,
      HttpStatus status,
      String title,
      String detail)
      throws IOException {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(title);
    problem.setType(URI.create("https://excercise1.local/problems/" + status.value()));
    problem.setInstance(URI.create(request.getRequestURI()));
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    if (status == HttpStatus.UNAUTHORIZED) {
      response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
    }
    response.getOutputStream().write(objectMapper.writeValueAsBytes(problem));
  }
}
