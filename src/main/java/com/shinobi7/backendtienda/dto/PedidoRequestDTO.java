
package com.shinobi7.backendtienda.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PedidoRequestDTO(

        @NotBlank
        @Size(max = 200)
        String direccionDespacho,

        @NotBlank
        @Size(max = 50)
        String comuna,

        @NotBlank
        @Size(max = 50)
        String region,

        @NotBlank
        @Size(max = 20)
        String telefono,

        @NotEmpty
        List<@Valid DetallePedidoRequestDTO> detalles

) {}
