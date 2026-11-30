
package com.shinobi7.backendtienda.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ProductoRequest(

        @NotBlank(message = "El ID es obligatorio")
        @Size(max = 20, message = "El ID no puede superar los 20 caracteres")
        String id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @Size(max = 100)
        String marca,

        @Size(max = 150)
        String fabricante,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal precio,

        @Size(max = 50)
        String categoria,

        @Size(max = 500)
        String imagen,

        @Size(max = 20)
        List<@NotBlank @Size(max = 500) String> imagenes,

        Boolean destacado,

        @NotNull
        @PositiveOrZero
        Integer stock,

        @PositiveOrZero
        Integer stockCritico,

        @Size(max = 2000)
        String descripcion,

        Boolean esProximo,

        @Size(max = 50)
        String llegada
) {}
