
package com.shinobi7.backendtienda.security;

import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filtro;

    private Usuario usuario;

    private final String correo = "prueba@shinobi7.cl";
    private final String token = "token-valido";

    @BeforeEach
    void setUp() {
        filtro = new JwtAuthenticationFilter(
                jwtService,
                usuarioRepository
        );

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo(correo);
        usuario.setNombre("Usuario Prueba");
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    private void ejecutarFiltro() throws Exception {
        filtro.doFilterInternal(request, response, filterChain);
    }

    @Test
    void continuarSinToken() throws Exception {
        when(request.getHeader("Authorization"))
                .thenReturn(null);

        ejecutarFiltro();

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, usuarioRepository);
    }

    @Test
    void rechazarTokenInvalido() throws Exception {
        when(request.getHeader("Authorization"))
                .thenReturn("Bearer token-invalido");

        when(jwtService.obtenerCorreo("token-invalido"))
                .thenThrow(new RuntimeException("Token inválido"));

        ejecutarFiltro();

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void rechazarUsuarioInexistente() throws Exception {
        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.obtenerCorreo(token))
                .thenReturn(correo);

        when(jwtService.validarToken(token, correo))
                .thenReturn(true);

        when(usuarioRepository.findByCorreoIgnoreCase(correo))
                .thenReturn(Optional.empty());

        ejecutarFiltro();

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void rechazarUsuarioDesactivado() throws Exception {
        usuario.setActivo(false);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.obtenerCorreo(token))
                .thenReturn(correo);

        when(jwtService.validarToken(token, correo))
                .thenReturn(true);

        when(usuarioRepository.findByCorreoIgnoreCase(correo))
                .thenReturn(Optional.of(usuario));

        ejecutarFiltro();

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void autenticarUsuarioCorrectamente() throws Exception {
        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.obtenerCorreo(token))
                .thenReturn(correo);

        when(jwtService.validarToken(token, correo))
                .thenReturn(true);

        when(usuarioRepository.findByCorreoIgnoreCase(correo))
                .thenReturn(Optional.of(usuario));

        ejecutarFiltro();

        Authentication autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertEquals(correo, autenticacion.getPrincipal());
        assertTrue(autenticacion.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CLIENTE")
                ));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void asignarRolAdministradorCorrectamente() throws Exception {
        usuario.setRol("ADMINISTRADOR");

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.obtenerCorreo(token))
                .thenReturn(correo);

        when(jwtService.validarToken(token, correo))
                .thenReturn(true);

        when(usuarioRepository.findByCorreoIgnoreCase(correo))
                .thenReturn(Optional.of(usuario));

        ejecutarFiltro();

        Authentication autenticacion =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(autenticacion);
        assertTrue(autenticacion.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMINISTRADOR")
                ));
    }
}
