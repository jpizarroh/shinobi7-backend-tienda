
package com.shinobi7.backendtienda.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DetallePedidoRequestDTO(

        @NotBlank
        @Size(max = 20)
        String productoId,

        @NotNull
        @Min(1)
        Integer cantidad

) {}
