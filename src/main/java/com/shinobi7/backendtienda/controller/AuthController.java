
package com.shinobi7.backendtienda.controller;

import com.shinobi7.backendtienda.dto.AuthResponse;
import com.shinobi7.backendtienda.dto.LoginRequest;
import com.shinobi7.backendtienda.dto.RegistroRequest;
import com.shinobi7.backendtienda.entity.Usuario;
import com.shinobi7.backendtienda.security.JwtService;
import com.shinobi7.backendtienda.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UsuarioService usuarioService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(
            @Valid @RequestBody RegistroRequest datos
    ) {
        Usuario usuario = usuarioService.registrarUsuario(
                datos.run(),
                datos.nombre(),
                datos.correo(),
                datos.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(crearRespuesta(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest datos
    ) {
        Usuario usuario = usuarioService.buscarParaLogin(datos.correo());

        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
            );
        }

        return ResponseEntity.ok(crearRespuesta(usuario));
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(
                usuario.getCorreo(),
                usuario.getRol()
        );

        return new AuthResponse(
                token,
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol()
        );
    }
}
