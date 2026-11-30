
package com.shinobi7.backendtienda.service;

import com.shinobi7.backendtienda.dto.ProductoRequest;
import com.shinobi7.backendtienda.entity.Producto;
import com.shinobi7.backendtienda.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto obtenerProducto(String id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"
                ));
    }

    public Producto crearProducto(ProductoRequest datos) {
        if (productoRepository.existsById(datos.id())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un producto con ese ID"
            );
        }

        Producto producto = new Producto();
        producto.setId(datos.id());

        copiarDatos(datos, producto);

        // El stock inicial solo se establece al crear el producto.
        producto.setStock(datos.stock());

        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(String id, ProductoRequest datos) {
        Producto producto = obtenerProducto(id);

        copiarDatos(datos, producto);

        // No modificar el stock: lo administra el POS.
        return productoRepository.save(producto);
    }

    public void eliminarProducto(String id) {
        Producto producto = obtenerProducto(id);
        productoRepository.delete(producto);
    }

    public List<Producto> buscarProductos(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarProductos();
        }
        return productoRepository.buscarPorTexto(texto.trim());
    }

    public List<Producto> listarPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La categoría es obligatoria"
            );
        }
        return productoRepository.findByCategoriaIgnoreCase(categoria.trim());
    }

    public List<Producto> listarDestacados() {
        return productoRepository.findByDestacadoTrue();
    }

    public List<Producto> listarProximos() {
        return productoRepository.findByEsProximoTrue();
    }

    public List<Producto> listarStockCritico() {
        return productoRepository.buscarProductosStockCritico();
    }

    private void copiarDatos(ProductoRequest datos, Producto producto) {
        producto.setNombre(datos.nombre());
        producto.setMarca(datos.marca());
        producto.setPrecio(datos.precio());
        producto.setCategoria(datos.categoria());
        producto.setDescripcion(datos.descripcion());

        producto.setImagenes(
                datos.imagenes() != null
                        ? new ArrayList<>(datos.imagenes())
                        : new ArrayList<>()
        );

        // La imagen principal se conserva como campo temporal.
        producto.setImagen(datos.imagen());

        // Campo temporal: no existe en la tabla compartida del POS.
        producto.setFabricante(datos.fabricante());

        producto.setDestacado(
                datos.destacado() != null && datos.destacado()
        );

        producto.setStockCritico(
                datos.stockCritico() != null ? datos.stockCritico() : 3
        );

        producto.setEsProximo(
                datos.esProximo() != null && datos.esProximo()
        );

        producto.setLlegada(datos.llegada());
    }
}
