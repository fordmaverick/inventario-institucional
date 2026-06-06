package com.example.inventario_institucional.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivoTecnologicoResponseDTO {
    private String identificadorTecnico;
    private String folioInventario;
    private String numeroSerie;
    private String marcaModelo;
    private String estado;
    private BigDecimal costoAdquisicion;
    private LocalDateTime fechaIngreso;

    // Campo específico para cumplir el Requerimiento 3.1
    private String nombreCategoria;
}