
package com.shinobi7.backendtienda.controller;

import com.shinobi7.backendtienda.dto.ProductoRequest;
import com.shinobi7.backendtienda.entity.Producto;
import com.shinobi7.backendtienda.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    private ProductoController productoController;

    private Producto producto;

    private ProductoRequest datos;

    @BeforeEach
    void setUp() {
        productoController = new ProductoController(productoService);

        producto = new Producto();
        producto.setId("FIG-001");
        producto.setNombre("Figura Zekrom");
        producto.setMarca("Pokemon");
        producto.setPrecio(new BigDecimal("189990"));
        producto.setCategoria("Figuras");
        producto.setDescripcion("Figura coleccionable");
        producto.setStock(10);
        producto.setStockCritico(3);
        producto.setDestacado(true);
        producto.setEsProximo(false);

        datos = new ProductoRequest(
                "FIG-001",
                "Figura Zekrom",
                "Pokemon",
                null,
                new BigDecimal("189990"),
                "Figuras",
                null,
                null,
                true,
                10,
                3,
                "Figura coleccionable",
                false,
                null
        );
    }

    @Test
    void listarProductosCorrectamente() {
        when(productoService.listarProductos())
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.listarProductos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().size());
        assertEquals("FIG-001", respuesta.getBody().get(0).getId());
    }

    @Test
    void obtenerProductoPorIdCorrectamente() {
        when(productoService.obtenerProducto("FIG-001"))
                .thenReturn(producto);

        ResponseEntity<Producto> respuesta =
                productoController.obtenerProducto("FIG-001");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("FIG-001", respuesta.getBody().getId());
    }

    @Test
    void buscarProductosCorrectamente() {
        when(productoService.buscarProductos("Zekrom"))
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.buscarProductos("Zekrom");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());

        verify(productoService).buscarProductos("Zekrom");
    }

    @Test
    void listarProductosPorCategoria() {
        when(productoService.listarPorCategoria("Figuras"))
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.listarPorCategoria("Figuras");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("Figuras", respuesta.getBody().get(0).getCategoria());
    }

    @Test
    void listarProductosDestacados() {
        when(productoService.listarDestacados())
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.listarDestacados();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().get(0).getDestacado());
    }

    @Test
    void listarProximosLanzamientos() {
        producto.setEsProximo(true);

        when(productoService.listarProximos())
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.listarProximos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().get(0).getEsProximo());
    }

    @Test
    void listarProductosConStockCritico() {
        producto.setStock(2);

        when(productoService.listarStockCritico())
                .thenReturn(List.of(producto));

        ResponseEntity<List<Producto>> respuesta =
                productoController.listarStockCritico();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(2, respuesta.getBody().get(0).getStock());
    }

    @Test
    void crearProductoCorrectamente() {
        when(productoService.crearProducto(datos))
                .thenReturn(producto);

        ResponseEntity<Producto> respuesta =
                productoController.crearProducto(datos);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("FIG-001", respuesta.getBody().getId());

        verify(productoService).crearProducto(datos);
    }

    @Test
    void actualizarProductoCorrectamente() {
        when(productoService.actualizarProducto("FIG-001", datos))
                .thenReturn(producto);

        ResponseEntity<Producto> respuesta =
                productoController.actualizarProducto("FIG-001", datos);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals("FIG-001", respuesta.getBody().getId());

        verify(productoService).actualizarProducto("FIG-001", datos);
    }

    @Test
    void eliminarProductoCorrectamente() {
        doNothing().when(productoService)
                .eliminarProducto("FIG-001");

        ResponseEntity<Void> respuesta =
                productoController.eliminarProducto("FIG-001");

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        assertNull(respuesta.getBody());

        verify(productoService).eliminarProducto("FIG-001");
    }
}
