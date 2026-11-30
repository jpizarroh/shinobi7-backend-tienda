
package com.shinobi7.backendtienda.dto.pos;

public record ApiResponsePOS<T>(
        Boolean success,
        String message,
        T data,
        Integer status
) {}
