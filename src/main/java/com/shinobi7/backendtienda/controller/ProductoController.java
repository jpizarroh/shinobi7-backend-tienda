
package com.shinobi7.backendtienda.controller;

import com.shinobi7.backendtienda.dto.ProductoRequest;
import com.shinobi7.backendtienda.entity.Producto;
import com.shinobi7.backendtienda.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // Listar todos los productos.
    @GetMapping
    public ResponseEntity<List<Producto>> listarProductos() {
        return ResponseEntity.ok(productoService.listarProductos());
    }

    // Obtener un producto por ID.
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable String id) {
        return ResponseEntity.ok(productoService.obtenerProducto(id));
    }

    // Buscar productos por texto.
    @GetMapping("/buscar")
    public ResponseEntity<List<Producto>> buscarProductos(
            @RequestParam String q
    ) {
        return ResponseEntity.ok(productoService.buscarProductos(q));
    }

    // Filtrar productos por categoría.
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Producto>> listarPorCategoria(
            @PathVariable String categoria
    ) {
        return ResponseEntity.ok(productoService.listarPorCategoria(categoria));
    }

    // Obtener productos destacados.
    @GetMapping("/destacados")
    public ResponseEntity<List<Producto>> listarDestacados() {
        return ResponseEntity.ok(productoService.listarDestacados());
    }

    // Obtener próximos lanzamientos.
    @GetMapping("/proximos")
    public ResponseEntity<List<Producto>> listarProximos() {
        return ResponseEntity.ok(productoService.listarProximos());
    }

    // Obtener productos con stock crítico.
    @GetMapping("/stock-critico")
    public ResponseEntity<List<Producto>> listarStockCritico() {
        return ResponseEntity.ok(productoService.listarStockCritico());
    }

    // Crear producto.
    @PostMapping
    public ResponseEntity<Producto> crearProducto(
            @Valid @RequestBody ProductoRequest producto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.crearProducto(producto));
    }

    // Actualizar producto.
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(
            @PathVariable String id,
            @Valid @RequestBody ProductoRequest producto
    ) {
        return ResponseEntity.ok(
                productoService.actualizarProducto(id, producto)
        );
    }

    // Eliminar producto.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable String id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}
