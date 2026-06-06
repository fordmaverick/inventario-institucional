package com.example.inventario_institucional.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ActivoTecnologicoRequestDTO {

    @NotBlank(message = "El número de serie es obligatorio")
    @Size(max = 100, message = "El número de serie no puede exceder los 100 caracteres")
    private String numeroSerie;

    @NotBlank(message = "La marca/modelo es obligatoria")
    @Size(max = 200, message = "La marca/modelo no puede exceder los 200 caracteres")
    private String marcaModelo;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;

    @NotNull(message = "El costo de adquisición es obligatorio")
    @PositiveOrZero(message = "Los costos negativos no están permitidos")
    private BigDecimal costoAdquisicion;

    @NotNull(message = "La categoría es obligatoria")
    private Long idCategoria;
}