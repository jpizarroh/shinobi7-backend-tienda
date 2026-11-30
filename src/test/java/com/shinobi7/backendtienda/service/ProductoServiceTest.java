
package com.shinobi7.backendtienda.service;

import com.shinobi7.backendtienda.dto.ProductoRequest;
import com.shinobi7.backendtienda.entity.Producto;
import com.shinobi7.backendtienda.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto producto;
    private ProductoRequest productoRequest;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId("FIG-001");
        producto.setNombre("Figura Naruto");
        producto.setMarca("Bandai");
        producto.setPrecio(new BigDecimal("59990"));
        producto.setCategoria("Anime");
        producto.setDescripcion("Figura coleccionable");
        producto.setStock(10);
        producto.setStockCritico(3);
        producto.setDestacado(true);
        producto.setEsProximo(false);

        productoRequest = new ProductoRequest(
                "FIG-001",
                "Figura Naruto",
                "Bandai",
                "Bandai Namco",
                new BigDecimal("59990"),
                "Anime",
                "https://ejemplo.cl/naruto.jpg",
                List.of("https://ejemplo.cl/naruto.jpg"),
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
        when(productoRepository.findAll())
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.listarProductos();

        assertEquals(1, resultado.size());
        assertEquals("FIG-001", resultado.get(0).getId());

        verify(productoRepository).findAll();
    }

    @Test
    void obtenerProductoCorrectamente() {
        when(productoRepository.findById("FIG-001"))
                .thenReturn(Optional.of(producto));

        Producto resultado = productoService.obtenerProducto("FIG-001");

        assertNotNull(resultado);
        assertEquals("Figura Naruto", resultado.getNombre());
    }

    @Test
    void rechazarProductoInexistente() {
        when(productoRepository.findById("FIG-999"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> productoService.obtenerProducto("FIG-999")
        );
    }

    @Test
    void crearProductoCorrectamente() {
        when(productoRepository.existsById("FIG-001"))
                .thenReturn(false);

        when(productoRepository.save(any(Producto.class)))
                .thenReturn(producto);

        Producto resultado = productoService.crearProducto(productoRequest);

        assertNotNull(resultado);
        assertEquals("FIG-001", resultado.getId());
        assertEquals("Figura Naruto", resultado.getNombre());

        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void rechazarCreacionDeProductoDuplicado() {
        when(productoRepository.existsById("FIG-001"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> productoService.crearProducto(productoRequest)
        );

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void actualizarProductoSinModificarStock() {
        producto.setStock(15);

        when(productoRepository.findById("FIG-001"))
                .thenReturn(Optional.of(producto));

        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Producto resultado = productoService.actualizarProducto(
                "FIG-001",
                productoRequest
        );

        assertEquals(15, resultado.getStock());
        assertEquals("Figura Naruto", resultado.getNombre());

        verify(productoRepository).save(producto);
    }

    @Test
    void rechazarActualizacionConIdDiferente() {
        when(productoRepository.findById("FIG-001"))
                .thenReturn(Optional.of(producto));

        ProductoRequest datosIncorrectos = new ProductoRequest(
                "FIG-002",
                "Figura Naruto",
                "Bandai",
                "Bandai Namco",
                new BigDecimal("59990"),
                "Anime",
                "https://ejemplo.cl/naruto.jpg",
                List.of("https://ejemplo.cl/naruto.jpg"),
                true,
                10,
                3,
                "Figura coleccionable",
                false,
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> productoService.actualizarProducto(
                        "FIG-001",
                        datosIncorrectos
                )
        );

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void eliminarProductoCorrectamente() {
        when(productoRepository.findById("FIG-001"))
                .thenReturn(Optional.of(producto));

        productoService.eliminarProducto("FIG-001");

        verify(productoRepository).delete(producto);
    }

    @Test
    void buscarProductosCorrectamente() {
        when(productoRepository.buscarPorTexto("Naruto"))
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.buscarProductos("Naruto");

        assertEquals(1, resultado.size());
        assertEquals("Figura Naruto", resultado.get(0).getNombre());
    }

    @Test
    void listarProductosPorCategoria() {
        when(productoRepository.findByCategoriaIgnoreCase("Anime"))
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.listarPorCategoria("Anime");

        assertEquals(1, resultado.size());
        assertEquals("Anime", resultado.get(0).getCategoria());
    }

    @Test
    void listarProductosDestacados() {
        when(productoRepository.findByDestacadoTrue())
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.listarDestacados();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getDestacado());
    }

    @Test
    void listarProductosProximos() {
        when(productoRepository.findByEsProximoTrue())
                .thenReturn(List.of());

        List<Producto> resultado = productoService.listarProximos();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listarProductosConStockCritico() {
        when(productoRepository.buscarProductosStockCritico())
                .thenReturn(List.of(producto));

        List<Producto> resultado = productoService.listarStockCritico();

        assertEquals(1, resultado.size());

        verify(productoRepository).buscarProductosStockCritico();
    }
}
