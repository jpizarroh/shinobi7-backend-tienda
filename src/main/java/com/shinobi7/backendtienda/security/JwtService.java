
package com.shinobi7.backendtienda.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private SecretKey signingKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);

        if (expiration <= 0) {
            throw new IllegalStateException(
                    "La duración del token JWT debe ser mayor que cero"
            );
        }
    }

    public String generarToken(String correo, String rol) {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }

        Date ahora = new Date();
        Date fechaExpiracion = new Date(ahora.getTime() + expiration);

        String rolNormalizado = rol
                .replace("ROLE_", "")
                .trim()
                .toUpperCase();

        return Jwts.builder()
                .claims(Map.of("roles", List.of(rolNormalizado)))
                .subject(correo.trim().toLowerCase())
                .issuedAt(ahora)
                .expiration(fechaExpiracion)
                .signWith(signingKey)
                .compact();
    }

    public String obtenerCorreo(String token) {
        return obtenerClaims(token).getSubject();
    }

    public String obtenerRol(String token) {
        Claims claims = obtenerClaims(token);

        List<?> roles = claims.get("roles", List.class);

        if (roles == null || roles.isEmpty()) {
            return null;
        }

        return roles.get(0).toString();
    }

    public boolean validarToken(String token, String correo) {
        try {
            Claims claims = obtenerClaims(token);

            String subject = claims.getSubject();
            Date fechaExpiracion = claims.getExpiration();

            return subject != null
                    && correo != null
                    && subject.equalsIgnoreCase(correo.trim())
                    && fechaExpiracion != null
                    && fechaExpiracion.after(new Date());

        } catch (Exception e) {
            return false;
        }
    }

    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
