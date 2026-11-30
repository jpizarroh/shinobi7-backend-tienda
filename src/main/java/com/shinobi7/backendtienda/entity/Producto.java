
package com.shinobi7.backendtienda.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @Column(length = 20, nullable = false)
    private String id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 100)
    private String marca;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(length = 50)
    private String categoria;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "producto_imagenes",
            joinColumns = @JoinColumn(name = "producto_id")
    )
    @Column(name = "imagen_url", length = 500)
    private List<String> imagenes = new ArrayList<>();

    @Column(nullable = false)
    private Boolean destacado = false;

    @Column(nullable = false)
    private Boolean esProximo = false;

    @Column(name = "llegada_estimada", length = 50)
    private String llegada;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_critico", nullable = false)
    private Integer stockCritico = 3;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Campos temporales para mantener compatibilidad
    // con el código actual de tu tienda.

    @Transient
    private String fabricante;

    @Transient
    private String imagen;
}
