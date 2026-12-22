package com.autoreview.autoreview.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

// Filtro eseguito una sola volta per ogni richiesta HTTP per validare il token JWT
@Component
public class JwtFilter extends OncePerRequestFilter {

    // Dependency injection dei componenti necessari per validare il token e caricare l'utente
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    public JwtFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // Controlla se l'header Authorization contiene un token nel formato "Bearer <token>"
        if (header != null && header.startsWith("Bearer ")) {
            try {
                // Rimuove il prefisso "Bearer " (7 caratteri), valida il token e carica l'utente dal DB
                String token = header.substring(7);
                String email = jwtUtil.extractEmail(token);
                UserDetails user = userDetailsService.loadUserByUsername(email);

                // Crea l'oggetto di autenticazione con i ruoli e lo salva nel SecurityContext per la richiesta corrente
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                // In caso di token scaduto, manomesso o utente non trovato, pulisce il contesto di sicurezza
                SecurityContextHolder.clearContext();
            }
        }

        // Passa la richiesta al filtro successivo nella catena di Spring Security
        filterChain.doFilter(request, response);
    }
}