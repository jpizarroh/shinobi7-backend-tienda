
package com.shinobi7.backendtienda.dto;

import java.math.BigDecimal;

public record DetallePedidoResponseDTO(
        String productoId,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {}
