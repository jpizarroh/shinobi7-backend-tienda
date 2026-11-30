
package com.shinobi7.backendtienda.service;

import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrarUsuario(
            String run,
            String nombre,
            String correo,
            String password
    ) {
        String correoNormalizado = correo.trim().toLowerCase();
        String runNormalizado = run.trim();

        if (usuarioRepository.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        if (usuarioRepository.existsByRun(runNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El RUN ya está registrado"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setRun(runNormalizado);
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    public Usuario buscarParaLogin(String correo) {
        String correoNormalizado = correo.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"
                ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta se encuentra desactivada"
            );
        }

        return usuario;
    }

    public Usuario buscarPorCorreo(String correo) {
        String correoNormalizado = correo.trim().toLowerCase();

        return usuarioRepository.findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
}
