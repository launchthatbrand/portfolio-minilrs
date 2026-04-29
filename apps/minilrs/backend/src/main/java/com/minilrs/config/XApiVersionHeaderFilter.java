package com.minilrs.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class XApiVersionHeaderFilter extends OncePerRequestFilter {

  private static final String XAPI_VERSION = "1.0.3";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    response.setHeader("X-Experience-API-Version", XAPI_VERSION);
    filterChain.doFilter(request, response);
  }
}
