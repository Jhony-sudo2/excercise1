package com.sa.excercise1.shared.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Asigna un identificador de correlación a cada petición y registra su resultado. Nunca registra
 * cuerpos, cabeceras ni query string, porque pueden contener credenciales o datos personales.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {
  public static final String HEADER = "X-Correlation-Id";
  public static final String MDC_KEY = "correlationId";

  private static final Logger LOG = LoggerFactory.getLogger(CorrelationIdFilter.class);
  private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");
  private static final String HEALTH_PATH = "/actuator/health";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String correlationId = resolveId(request.getHeader(HEADER));
    long startedAt = System.nanoTime();
    boolean completed = false;
    MDC.put(MDC_KEY, correlationId);
    response.setHeader(HEADER, correlationId);
    try {
      chain.doFilter(request, response);
      completed = true;
    } finally {
      logResult(request, completed ? response.getStatus() : 500, startedAt);
      MDC.remove(MDC_KEY);
    }
  }

  private static String resolveId(String received) {
    return received != null && VALID_ID.matcher(received).matches()
        ? received
        : UUID.randomUUID().toString();
  }

  private static void logResult(HttpServletRequest request, int status, long startedAt) {
    // Los sondeos de salud correctos se repiten cada pocos segundos: solo interesan si fallan
    boolean routineProbe = status < 400 && HEALTH_PATH.equals(request.getRequestURI());
    LOG.atLevel(routineProbe ? Level.DEBUG : Level.INFO)
        .addKeyValue("method", request.getMethod())
        .addKeyValue("path", request.getRequestURI())
        .addKeyValue("status", status)
        .addKeyValue("durationMs", (System.nanoTime() - startedAt) / 1_000_000)
        .log("{} {} -> {}", request.getMethod(), request.getRequestURI(), status);
  }
}
