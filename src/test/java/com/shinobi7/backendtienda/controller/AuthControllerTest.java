
package com.shinobi7.backendtienda.controller;

import com.shinobi7.backendtienda.dto.AuthResponse;
import com.shinobi7.backendtienda.dto.LoginRequest;
import com.shinobi7.backendtienda.dto.RegistroRequest;
import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.security.JwtService;
import com.shinobi7.backendtienda.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthController authController;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        authController = new AuthController(
                usuarioService,
                passwordEncoder,
                jwtService
        );

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRun("12345678-9");
        usuario.setNombre("Usuario Prueba");
        usuario.setCorreo("prueba@shinobi7.cl");
        usuario.setPassword("passwordCodificada");
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);
    }

    @Test
    void registrarUsuarioCorrectamente() {
        RegistroRequest datos = new RegistroRequest(
                "12345678-9",
                "Usuario Prueba",
                "prueba@shinobi7.cl",
                "Password123"
        );

        when(usuarioService.registrarUsuario(
                datos.run(),
                datos.nombre(),
                datos.correo(),
                datos.password()
        )).thenReturn(usuario);

        when(jwtService.generarToken(
                usuario.getCorreo(),
                usuario.getRol()
        )).thenReturn("token-generado");

        ResponseEntity<AuthResponse> respuesta =
                authController.registrar(datos);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("token-generado", respuesta.getBody().token());
        assertEquals(usuario.getCorreo(), respuesta.getBody().correo());
    }

    @Test
    void iniciarSesionCorrectamente() {
        LoginRequest datos = new LoginRequest(
                "prueba@shinobi7.cl",
                "Password123"
        );

        when(usuarioService.buscarParaLogin(anyString()))
                .thenReturn(usuario);

        when(passwordEncoder.matches(
                datos.password(),
                usuario.getPassword()
        )).thenReturn(true);

        when(jwtService.generarToken(
                usuario.getCorreo(),
                usuario.getRol()
        )).thenReturn("token-generado");

        ResponseEntity<AuthResponse> respuesta =
                authController.login(datos);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("token-generado", respuesta.getBody().token());
        assertEquals("CLIENTE", respuesta.getBody().rol());
    }

    @Test
    void rechazarInicioSesionConPasswordIncorrecta() {
        LoginRequest datos = new LoginRequest(
                "prueba@shinobi7.cl",
                "PasswordIncorrecta"
        );

        when(usuarioService.buscarParaLogin(anyString()))
                .thenReturn(usuario);

        when(passwordEncoder.matches(
                datos.password(),
                usuario.getPassword()
        )).thenReturn(false);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authController.login(datos)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                excepcion.getStatusCode().value()
        );

        assertEquals(
                "Credenciales incorrectas",
                excepcion.getReason()
        );

        verify(jwtService, never()).generarToken(
                anyString(),
                anyString()
        );
    }

    @Test
    void rechazarInicioSesionConUsuarioInexistente() {
        LoginRequest datos = new LoginRequest(
                "inexistente@shinobi7.cl",
                "Password123"
        );

        when(usuarioService.buscarParaLogin(anyString()))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"
                ));

        assertThrows(
                ResponseStatusException.class,
                () -> authController.login(datos)
        );

        verify(passwordEncoder, never()).matches(
                anyString(),
                anyString()
        );

        verify(jwtService, never()).generarToken(
                anyString(),
                anyString()
        );
    }

    @Test
    void devolverDatosCorrectosEnLaRespuestaDeAutenticacion() {
        LoginRequest datos = new LoginRequest(
                "prueba@shinobi7.cl",
                "Password123"
        );

        when(usuarioService.buscarParaLogin(anyString()))
                .thenReturn(usuario);

        when(passwordEncoder.matches(
                datos.password(),
                usuario.getPassword()
        )).thenReturn(true);

        when(jwtService.generarToken(
                usuario.getCorreo(),
                usuario.getRol()
        )).thenReturn("token-generado");

        ResponseEntity<AuthResponse> respuesta =
                authController.login(datos);

        AuthResponse cuerpo = respuesta.getBody();

        assertNotNull(cuerpo);
        assertEquals(1L, cuerpo.id());
        assertEquals("12345678-9", cuerpo.run());
        assertEquals("Usuario Prueba", cuerpo.nombre());
        assertEquals("prueba@shinobi7.cl", cuerpo.correo());
        assertEquals("CLIENTE", cuerpo.rol());
        assertEquals("token-generado", cuerpo.token());
    }
}
