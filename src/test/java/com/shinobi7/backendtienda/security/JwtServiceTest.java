
package com.shinobi7.backendtienda.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private SecretKey signingKey;

    private final String correo = "prueba@shinobi7.cl";
    private final String rol = "CLIENTE";

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();

        String clave = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901"
                        .getBytes(StandardCharsets.UTF_8)
        );

        setField(jwtService, "secret", clave);
        setField(jwtService, "expiration", 86400000L);

        jwtService.init();

        signingKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(clave)
        );
    }

    private void setField(Object objeto, String nombre, Object valor)
            throws Exception {

        Field field = objeto.getClass().getDeclaredField(nombre);
        field.setAccessible(true);
        field.set(objeto, valor);
    }

    @Test
    void generarTokenCorrectamente() {
        String token = jwtService.generarToken(correo, rol);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void obtenerCorreoDelToken() {
        String token = jwtService.generarToken(correo, rol);

        String resultado = jwtService.obtenerCorreo(token);

        assertEquals(correo, resultado);
    }

    @Test
    void obtenerRolDelToken() {
        String token = jwtService.generarToken(correo, rol);

        String resultado = jwtService.obtenerRol(token);

        assertEquals(rol, resultado);
    }

    @Test
    void validarTokenCorrectamente() {
        String token = jwtService.generarToken(correo, rol);

        assertTrue(jwtService.validarToken(token, correo));
    }

    @Test
    void rechazarTokenConCorreoDiferente() {
        String token = jwtService.generarToken(correo, rol);

        assertFalse(
                jwtService.validarToken(token, "otro@shinobi7.cl")
        );
    }

    @Test
    void rechazarTokenInvalido() {
        assertFalse(
                jwtService.validarToken("token-invalido", correo)
        );
    }

    @Test
    void rechazarTokenExpirado() {
        Date ahora = new Date();

        String tokenExpirado = Jwts.builder()
                .subject(correo)
                .issuedAt(new Date(ahora.getTime() - 20000))
                .expiration(new Date(ahora.getTime() - 10000))
                .signWith(signingKey)
                .compact();

        assertFalse(
                jwtService.validarToken(tokenExpirado, correo)
        );
    }

    @Test
    void normalizarCorreoYRolAlGenerarToken() {
        String token = jwtService.generarToken(
                " PRUEBA@SHINOBI7.CL ",
                "ROLE_ADMINISTRADOR"
        );

        assertEquals(
                "prueba@shinobi7.cl",
                jwtService.obtenerCorreo(token)
        );

        assertEquals(
                "ADMINISTRADOR",
                jwtService.obtenerRol(token)
        );
    }
}
