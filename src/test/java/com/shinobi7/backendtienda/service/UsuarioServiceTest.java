
package com.shinobi7.backendtienda.service;

import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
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
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString()))
                .thenReturn(false);

        when(usuarioRepository.existsByRun(anyString()))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("passwordCodificada");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuario);

        Usuario resultado = usuarioService.registrarUsuario(
                "12345678-9",
                "Usuario Prueba",
                "prueba@shinobi7.cl",
                "Password123"
        );

        assertNotNull(resultado);
        assertEquals("prueba@shinobi7.cl", resultado.getCorreo());
        assertEquals("CLIENTE", resultado.getRol());
        assertEquals(true, resultado.getActivo());

        verify(passwordEncoder).encode("Password123");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void rechazarRegistroConCorreoDuplicado() {
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString()))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.registrarUsuario(
                        "12345678-9",
                        "Usuario Prueba",
                        "prueba@shinobi7.cl",
                        "Password123"
                )
        );

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void rechazarRegistroConRunDuplicado() {
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString()))
                .thenReturn(false);

        when(usuarioRepository.existsByRun(anyString()))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.registrarUsuario(
                        "12345678-9",
                        "Usuario Prueba",
                        "prueba@shinobi7.cl",
                        "Password123"
                )
        );

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void iniciarSesionConUsuarioActivo() {
        when(usuarioRepository.findByCorreoIgnoreCase("prueba@shinobi7.cl"))
                .thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.buscarParaLogin(
                "prueba@shinobi7.cl"
        );

        assertNotNull(resultado);
        assertEquals("prueba@shinobi7.cl", resultado.getCorreo());
    }

    @Test
    void rechazarInicioSesionConUsuarioInactivo() {
        usuario.setActivo(false);

        when(usuarioRepository.findByCorreoIgnoreCase("prueba@shinobi7.cl"))
                .thenReturn(Optional.of(usuario));

        assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.buscarParaLogin("prueba@shinobi7.cl")
        );
    }

    @Test
    void rechazarInicioSesionConUsuarioInexistente() {
        when(usuarioRepository.findByCorreoIgnoreCase("inexistente@shinobi7.cl"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.buscarParaLogin("inexistente@shinobi7.cl")
        );
    }
}
