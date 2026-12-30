package com.gage.customer.service.config;

import com.gage.customer.service.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTHORITIES_CLAIM = "authorities";

    private final JwtParser jwtParser;

    public JwtAuthenticationFilter(JwtProperties jwtProperties) {

        String base64Key = Objects.requireNonNull(jwtProperties.secret().key(),
                "JWT secret key must not be null");

        byte[] keyBytes = Decoders.BASE64.decode(base64Key);

        SecretKey signingKey = Keys.hmacShaKeyFor(keyBytes);

        this.jwtParser = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                // Activar cuando auth-service emita estos claims:
                // .requireIssuer("auth-service")
                // .requireAudience("customer-service")
                .setAllowedClockSkewSeconds(30)
                .build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtParser.parseClaimsJws(token).getBody();

            String username = claims.getSubject();
            if (username == null || username.isBlank()) {
                throw new JwtException("JWT subject is missing or blank");
            }

            List<SimpleGrantedAuthority> authorities = extractAuthorities(claims);

            var authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    authorities
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (JwtException e) {
            SecurityContextHolder.clearContext(); // Limpia el contexto si el token es inválido
            log.error("JWT authentication failed: {}", e.getMessage());
        }

        chain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> extractAuthorities(Claims claims) {
        Object rawAuthorities = claims.get(AUTHORITIES_CLAIM);
        if (!(rawAuthorities instanceof Collection<?> collection)) {
            throw new JwtException("JWT authorities claim is missing or not a collection");
        }

        return collection.stream()
                .map(value -> {
                    if (!(value instanceof String authority) || authority.isBlank()) {
                        throw new JwtException("Invalid JWT authority entry");
                    }
                    return new SimpleGrantedAuthority(authority);
                })
                .toList();
    }

}
