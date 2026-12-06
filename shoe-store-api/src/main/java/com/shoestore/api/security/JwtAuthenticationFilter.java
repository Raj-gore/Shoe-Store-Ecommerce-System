
package com.shoestore.api.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null) {
            System.out.println("Bearer Prefix: " +
                    authHeader.startsWith("Bearer "));
        }

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                java.util.List.of(
                                        new SimpleGrantedAuthority("ROLE_" + role)
                                )
                        );

                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);

                System.out.println("JWT Authenticated: " + authentication.isAuthenticated());
                System.out.println("JWT Authorities: " + authentication.getAuthorities());
                System.out.println("JWT Authentication Set: " +
                        SecurityContextHolder.getContext().getAuthentication().getAuthorities());

            } catch (Exception ex) {
                ex.printStackTrace();
                SecurityContextHolder.clearContext();
            }
        }
        System.out.println("Before Security Chain: " +
                SecurityContextHolder.getContext().getAuthentication());
        filterChain.doFilter(request, response);
    }
}
