package com.example.inventario_institucional.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReporteResponseDTO {
    private int status;
    private String message;
    private String fileName;
    private String fileBase64;
}