
package com.shinobi7.backendtienda.security;

import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        String correo;

        try {
            correo = jwtService.obtenerCorreo(token);

            if (!jwtService.validarToken(token, correo)) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

        } catch (RuntimeException e) {
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            Usuario usuario = usuarioRepository
                    .findByCorreoIgnoreCase(correo)
                    .orElse(null);

            if (usuario != null
                    && Boolean.TRUE.equals(usuario.getActivo())
                    && usuario.getRol() != null) {

                String rol = usuario.getRol()
                        .replace("ROLE_", "")
                        .trim()
                        .toUpperCase();

                if (!rol.isBlank()) {

                    UsernamePasswordAuthenticationToken autenticacion =
                            new UsernamePasswordAuthenticationToken(
                                    correo,
                                    null,
                                    List.of(
                                            new SimpleGrantedAuthority("ROLE_" + rol)
                                    )
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(autenticacion);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
