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
import org.springframework.util.StringUtils;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.skillsathi.backend.auth.constants.Constants;

/**
 * Custom JWT Authentication Filter Chain
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JWTService jwtService;

    public JwtAuthenticationFilter(JWTService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Read Cookies from the request
        Cookie[] cookies = request.getCookies();
        String token = null;

        // Filtering access Token from the cookies
        if (cookies != null) {
            token = Arrays.stream(request.getCookies())
                    .filter(cookie -> Constants.ACCESS_TOKEN.equals(cookie.getName()))
                    .map((cookie) -> cookie.getValue())
                    .findFirst().orElse(null);
        }

        // Verifying the token and Storing the JWT and Role in the Security Context
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = jwtService.decode(token);

                // Extract the claims from decoded JWT Token
                Map<String, Object> claims = jwtService.decodeToken(token);

                if (JWTService.TokenType.ACCESS_TOKEN.name().equals(claims.get(Constants.TOKEN_TYPE))) {
                    Object roleClaim = claims.get(Constants.ROLE);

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
