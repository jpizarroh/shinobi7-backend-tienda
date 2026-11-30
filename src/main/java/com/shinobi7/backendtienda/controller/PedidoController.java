
package com.shinobi7.backendtienda.controller;

import com.shinobi7.backendtienda.dto.PedidoRequestDTO;
import com.shinobi7.backendtienda.dto.PedidoResponseDTO;
import com.shinobi7.backendtienda.dto.DetallePedidoResponseDTO;
import com.shinobi7.backendtienda.entity.DetallePedido;
import com.shinobi7.backendtienda.entity.Pedido;
import com.shinobi7.backendtienda.repository.PedidoRepository;
import com.shinobi7.backendtienda.service.PedidoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "http://localhost:5173")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;

    public PedidoController(
            PedidoService pedidoService,
            PedidoRepository pedidoRepository
    ) {
        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
    }

    // Crear un pedido
    @PostMapping
    public ResponseEntity<PedidoResponseDTO> crearPedido(
            @Valid @RequestBody PedidoRequestDTO request,
            Authentication authentication
    ) {
        String correoCliente = authentication.getName();

        Pedido pedido = pedidoService.crearPedido(
                correoCliente,
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertirPedidoDTO(pedido));
    }

    // Consultar historial de pedidos del cliente autenticado
    @GetMapping("/mis-pedidos")
    @Transactional(readOnly = true)
    public ResponseEntity<List<PedidoResponseDTO>> obtenerMisPedidos(
            Authentication authentication
    ) {
        String correoCliente = authentication.getName();

        List<PedidoResponseDTO> pedidos = pedidoRepository
                .findByCorreoClienteOrderByFechaCreacionDesc(correoCliente)
                .stream()
                .map(this::convertirPedidoDTO)
                .toList();

        return ResponseEntity.ok(pedidos);
    }

    // Consultar un pedido específico
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<PedidoResponseDTO> obtenerPedido(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String correoCliente = authentication.getName();

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                ));

        // Verificar que el pedido pertenezca al cliente autenticado
        if (!pedido.getCorreoCliente().equals(correoCliente)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado"
            );
        }

        return ResponseEntity.ok(convertirPedidoDTO(pedido));
    }

    // Convertir entidad Pedido a DTO
    private PedidoResponseDTO convertirPedidoDTO(Pedido pedido) {

        List<DetallePedidoResponseDTO> detalles = pedido.getDetalles()
                .stream()
                .map(this::convertirDetalleDTO)
                .toList();

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getNumeroPedido(),
                pedido.getCorreoCliente(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getDireccionDespacho(),
                pedido.getComuna(),
                pedido.getRegion(),
                pedido.getTelefono(),
                pedido.getFechaCreacion(),
                detalles
        );
    }

    // Convertir entidad DetallePedido a DTO
    private DetallePedidoResponseDTO convertirDetalleDTO(
            DetallePedido detalle
    ) {
        return new DetallePedidoResponseDTO(
                detalle.getProductoId(),
                detalle.getNombreProducto(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
        );
    }
}
