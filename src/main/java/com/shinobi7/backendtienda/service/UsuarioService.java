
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
        String correoNormalizado = correo.toLowerCase().trim();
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

    public Usuario buscarPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(
                correo.trim()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
        ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La cuenta se encuentra desactivada"
            );
        }

        return usuario;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
}
