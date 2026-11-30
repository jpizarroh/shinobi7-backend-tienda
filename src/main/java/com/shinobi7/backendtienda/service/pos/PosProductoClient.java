
package com.shinobi7.backendtienda.service.pos;

import com.shinobi7.backendtienda.dto.pos.ApiResponsePOS;
import com.shinobi7.backendtienda.dto.pos.PosProductoResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PosProductoClient {

    private final RestClient posRestClient;

    public PosProductoClient(RestClient posRestClient) {
        this.posRestClient = posRestClient;
    }

    public PosProductoResponse obtenerProducto(String productoId) {

        ApiResponsePOS<PosProductoResponse> respuesta =
                posRestClient.get()
                        .uri("/productos/public/{id}", productoId)
                        .retrieve()
                        .body(new ParameterizedTypeReference<
                                ApiResponsePOS<PosProductoResponse>>() {});

        if (respuesta == null
                || !Boolean.TRUE.equals(respuesta.success())
                || respuesta.data() == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se pudo obtener el producto desde el POS"
            );
        }

        return respuesta.data();
    }
}
