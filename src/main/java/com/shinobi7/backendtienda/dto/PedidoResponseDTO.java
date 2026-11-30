
package com.shinobi7.backendtienda.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        String numeroPedido,
        String correoCliente,
        String estado,
        BigDecimal total,
        String direccionDespacho,
        String comuna,
        String region,
        String telefono,
        LocalDateTime fechaCreacion,
        List<DetallePedidoResponseDTO> detalles
) {}
