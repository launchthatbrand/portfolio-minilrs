package com.minilrs.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ScopeAwareBasicAuthFilter extends OncePerRequestFilter {

  private final ObjectMapper objectMapper;

  public ScopeAwareBasicAuthFilter(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
      filterChain.doFilter(request, response);
      return;
    }

    String requiredScope = requiredScope(request.getRequestURI(), request.getMethod());
    if (requiredScope == null) {
      filterChain.doFilter(request, response);
      return;
    }

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
      writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
      return;
    }

    Set<String> grantedScopes = authentication.getAuthorities().stream()
        .map(authority -> authority.getAuthority())
        .collect(Collectors.toSet());

    if (!grantedScopes.contains(requiredScope)) {
      writeError(
          response,
          HttpServletResponse.SC_FORBIDDEN,
          "Missing required scope: " + requiredScope);
      return;
    }

    filterChain.doFilter(request, response);
  }

  private String requiredScope(String path, String method) {
    boolean readMethod = "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method);

    if (path.startsWith("/xapi/statements")) {
      return readMethod ? "statements:read" : "statements:write";
    }
    if (path.startsWith("/xapi/activities/state")) {
      return readMethod ? "state:read" : "state:write";
    }
    if (path.startsWith("/xapi/activities/profile")) {
      return readMethod ? "profile:read" : "profile:write";
    }
    if (path.startsWith("/xapi/activities")) {
      return "state:read";
    }
    if (path.startsWith("/xapi/agents/profile")) {
      return readMethod ? "profile:read" : "profile:write";
    }
    if (path.startsWith("/xapi/agents")) {
      return "profile:read";
    }
    if (path.startsWith("/xapi/about")) {
      return "statements:read";
    }
    if (path.startsWith("/api/dashboard")) {
      return "dashboard:read";
    }
    if (path.startsWith("/api/credentials")) {
      return readMethod ? "credentials:read" : "credentials:write";
    }

    return null;
  }

  private void writeError(HttpServletResponse response, int status, String message) throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.getWriter().write(objectMapper.writeValueAsString(Map.of("message", message)));
  }
}
