
package com.shinobi7.backendtienda.repository;

import com.shinobi7.backendtienda.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

    @Query("""
        SELECT p FROM Producto p
        WHERE LOWER(p.id) LIKE LOWER(CONCAT('%', :texto, '%'))
           OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
           OR LOWER(COALESCE(p.marca, '')) LIKE LOWER(CONCAT('%', :texto, '%'))
           OR LOWER(COALESCE(p.descripcion, '')) LIKE LOWER(CONCAT('%', :texto, '%'))
    """)
    List<Producto> buscarPorTexto(@Param("texto") String texto);

    List<Producto> findByCategoriaIgnoreCase(String categoria);

    List<Producto> findByDestacadoTrue();

    List<Producto> findByEsProximoTrue();

    @Query("""
        SELECT p FROM Producto p
        WHERE p.stock <= p.stockCritico
    """)
    List<Producto> buscarProductosStockCritico();
}
