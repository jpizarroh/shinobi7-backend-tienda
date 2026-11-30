
package com.shinobi7.backendtienda.repository;

import com.shinobi7.backendtienda.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByCorreoClienteOrderByFechaCreacionDesc(String correoCliente);

    Optional<Pedido> findByNumeroPedido(String numeroPedido);

    boolean existsByNumeroPedido(String numeroPedido);
}
