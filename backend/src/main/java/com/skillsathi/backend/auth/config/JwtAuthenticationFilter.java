package com.skillsathi.backend.auth.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.skillsathi.backend.utility.service.JWTService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.util.StringUtils;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.skillsathi.backend.auth.controller.AuthController;

/**
 * Authenticates requests using a valid access-token cookie.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JWTService jwtService;
    private final JwtDecoder jwtDecoder;

    public JwtAuthenticationFilter(JWTService jwtService, JwtDecoder jwtDecoder) {
        this.jwtService = jwtService;
        this.jwtDecoder = jwtDecoder;
    }

    /**
     * Reads only the accessToken cookie, verifies its signature and access-token
     * type, and maps the role claim to a Spring authority. Missing cookies are
     * left unauthenticated for Spring Security to handle; invalid tokens clear
     * the context and continue through the normal authorization rules.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        Cookie[] cookies = request.getCookies();
        String token = null;

        // Filtering access Token from the cookies
        if (cookies != null) {
            token = Arrays.stream(request.getCookies())
                    .filter(cookie -> AuthController.ACCESS_TOKEN.equals(cookie.getName()))
                    .map((cookie) -> cookie.getValue())
                    .findFirst().orElse(null);
        }

        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = jwtDecoder.decode(token);
                Map<String, Object> claims = jwtService.decodeToken(token);
                if (JWTService.TokenType.ACCESS_TOKEN.name().equals(claims.get(JWTService.TOKEN_TYPE))) {
                    Object roleClaim = claims.get(JWTService.ROLE);
                    List<SimpleGrantedAuthority> authorities = "ADMIN".equals(roleClaim)
                            ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                            : List.of(new SimpleGrantedAuthority("ROLE_USER"));
                    JwtAuthenticationToken jwtAuthenticationToken = new JwtAuthenticationToken(jwt, authorities);
                    SecurityContextHolder.getContext().setAuthentication(jwtAuthenticationToken);
                }
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
