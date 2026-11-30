
package com.shinobi7.backendtienda.dto;

public record AuthResponse(
        String token,
        Long id,
        String run,
        String nombre,
        String correo,
        String rol
) {}
