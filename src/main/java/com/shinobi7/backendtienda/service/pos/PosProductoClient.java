
package com.shinobi7.backendtienda.service.pos;

import com.shinobi7.backendtienda.dto.pos.ApiResponsePOS;
import com.shinobi7.backendtienda.dto.pos.PosProductoResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PosProductoClient {

    private final RestClient posRestClient;

    public PosProductoClient(RestClient posRestClient) {
        this.posRestClient = posRestClient;
    }

    public PosProductoResponse obtenerProducto(String productoId) {

        try {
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
                        HttpStatus.BAD_GATEWAY,
                        "El POS devolvió una respuesta inválida"
                );
            }

            return respuesta.data();

        } catch (HttpClientErrorException.NotFound e) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El producto no existe en el POS"
            );

        } catch (ResourceAccessException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo establecer conexión con el POS"
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Error al consultar el producto en el POS"
            );
        }
    }
}
