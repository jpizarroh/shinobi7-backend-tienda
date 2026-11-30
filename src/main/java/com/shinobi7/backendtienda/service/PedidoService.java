
package com.shinobi7.backendtienda.service;

import com.shinobi7.backendtienda.dto.PedidoRequestDTO;
import com.shinobi7.backendtienda.dto.DetallePedidoRequestDTO;
import com.shinobi7.backendtienda.dto.pos.PosProductoResponse;
import com.shinobi7.backendtienda.entity.DetallePedido;
import com.shinobi7.backendtienda.entity.Pedido;
import com.shinobi7.backendtienda.repository.PedidoRepository;
import com.shinobi7.backendtienda.service.pos.PosProductoClient;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PosProductoClient posProductoClient;

    public PedidoService(
            PedidoRepository pedidoRepository,
            PosProductoClient posProductoClient
    ) {
        this.pedidoRepository = pedidoRepository;
        this.posProductoClient = posProductoClient;
    }

    @Transactional
    public Pedido crearPedido(String correoCliente, PedidoRequestDTO request) {

        if (correoCliente == null || correoCliente.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al cliente"
            );
        }

        if (request == null
                || request.detalles() == null
                || request.detalles().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido debe contener al menos un producto"
            );
        }

        // Agrupar productos repetidos y sumar sus cantidades.
        Map<String, Integer> cantidadesPorProducto = new LinkedHashMap<>();

        for (DetallePedidoRequestDTO item : request.detalles()) {

            if (item == null
                    || item.productoId() == null
                    || item.productoId().isBlank()
                    || item.cantidad() == null
                    || item.cantidad() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Los productos y sus cantidades deben ser válidos"
                );
            }

            try {
                cantidadesPorProducto.merge(
                        item.productoId(),
                        item.cantidad(),
                        Math::addExact
                );
            } catch (ArithmeticException e) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cantidad solicitada es demasiado grande"
                );
            }
        }

        Pedido pedido = new Pedido();

        pedido.setNumeroPedido(
                "SHI-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase()
        );

        pedido.setCorreoCliente(correoCliente);
        pedido.setEstado("PENDIENTE");
        pedido.setDireccionDespacho(request.direccionDespacho());
        pedido.setComuna(request.comuna());
        pedido.setRegion(request.region());
        pedido.setTelefono(request.telefono());

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entrada : cantidadesPorProducto.entrySet()) {

            String productoId = entrada.getKey();
            Integer cantidad = entrada.getValue();

            PosProductoResponse producto =
                    posProductoClient.obtenerProducto(productoId);

            if (producto.id() == null || producto.nombre() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "El POS devolvió información incompleta del producto"
                );
            }

            if (!Boolean.TRUE.equals(producto.disponible())
                    || Boolean.TRUE.equals(producto.esProximo())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El producto no está disponible: " + producto.nombre()
                );
            }

            if (producto.stock() == null
                    || producto.stock() < cantidad) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para: " + producto.nombre()
                );
            }

            if (producto.precio() == null
                    || producto.precio().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "El POS devolvió un precio inválido"
                );
            }

            BigDecimal subtotal = producto.precio()
                    .multiply(BigDecimal.valueOf(cantidad));

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);
            detalle.setProductoId(producto.id());
            detalle.setNombreProducto(producto.nombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.precio());
            detalle.setSubtotal(subtotal);

            pedido.getDetalles().add(detalle);

            total = total.add(subtotal);
        }

        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }
}
