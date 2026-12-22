
package inbisStage.gestionale.security;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthFIlter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFIlter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String headerauth = request.getHeader("Authorization");

        if (headerauth == null || !headerauth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = headerauth.substring(7);

        try {
            // Estraiamo l'utente dal JWT
            UtentePrincipal u = jwtService.estraiUtente(token);
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
            
                // Recuperiamo le autorizzazioni dell'utente
                Collection<GrantedAuthority> autorizzazioni =
                        jwtService.getAutorizzazioniUtente(u);

                // Creiamo l'autenticazione Spring Security
                UsernamePasswordAuthenticationToken autenticazione =
                        new UsernamePasswordAuthenticationToken(
                                u,
                                null,
                                autorizzazioni
                        );

                autenticazione.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Inseriamo l'utente nel SecurityContext
                SecurityContextHolder.getContext().setAuthentication(autenticazione);
            }

        } catch (Exception e) {
            e.printStackTrace();

            SecurityContextHolder.clearContext();

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Token non valido"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}