package com.example.inventario_institucional.exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String message;

    // Plus Institucional: Identificador único para rastrear el error en los logs del servidor
    private String traceId;
}