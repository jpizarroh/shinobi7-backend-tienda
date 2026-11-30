
package com.shinobi7.backendtienda.dto.pos;

import java.math.BigDecimal;
import java.util.List;

public record PosProductoResponse(
        String id,
        String nombre,
        String marca,
        BigDecimal precio,
        String categoria,
        String descripcion,
        List<String> imagenes,
        Boolean destacado,
        Boolean esProximo,
        String llegadaEstimada,
        Integer stock,
        Integer stockCritico,
        Boolean stockCriticoAlerta,
        Boolean disponible
) {}
