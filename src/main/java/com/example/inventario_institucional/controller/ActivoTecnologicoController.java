package com.example.inventario_institucional.controller;

import com.example.inventario_institucional.dto.request.ActivoTecnologicoRequestDTO;
import com.example.inventario_institucional.dto.response.ActivoTecnologicoResponseDTO;
import com.example.inventario_institucional.dto.response.ReporteResponseDTO;
import com.example.inventario_institucional.service.ActivoTecnologicoService;
import com.example.inventario_institucional.service.ReporteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/activos")
@RequiredArgsConstructor
public class ActivoTecnologicoController {

    private final ActivoTecnologicoService activoService;
    private final ReporteService reporteService;

    // Endpoint para el registro de nuevos activos
    @PostMapping
    public ResponseEntity<ActivoTecnologicoResponseDTO> registrarActivo(
            @Valid @RequestBody ActivoTecnologicoRequestDTO dto) {
        ActivoTecnologicoResponseDTO response = activoService.registrarActivo(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Endpoint para la actualización de activos existentes
    @PutMapping("/{id}")
    public ResponseEntity<ActivoTecnologicoResponseDTO> actualizarActivo(
            @PathVariable String id,
            @Valid @RequestBody ActivoTecnologicoRequestDTO dto) {
        ActivoTecnologicoResponseDTO response = activoService.actualizarActivo(id, dto);
        return ResponseEntity.ok(response);
    }

    // Endpoint para consultas y búsqueda dinámica con paginación
    @GetMapping
    public ResponseEntity<Page<ActivoTecnologicoResponseDTO>> buscarActivos(
            @RequestParam(required = false) String numeroSerie,
            @RequestParam(required = false) String marcaModelo,
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) BigDecimal costoMin,
            @RequestParam(required = false) BigDecimal costoMax,
            Pageable pageable) {

        Page<ActivoTecnologicoResponseDTO> resultados = activoService.buscarActivos(
                numeroSerie, marcaModelo, idCategoria, estado, costoMin, costoMax, pageable);

        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/reporte")
    public ResponseEntity<ReporteResponseDTO> descargarReporteZip(
            @RequestParam(required = false) String numeroSerie,
            @RequestParam(required = false) String marcaModelo,
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) BigDecimal costoMin,
            @RequestParam(required = false) BigDecimal costoMax) {

        // Utilizamos Pageable.unpaged() para extraer todos los registros que coincidan con los filtros, sin límite de página
        Page<ActivoTecnologicoResponseDTO> resultados = activoService.buscarActivos(
                numeroSerie, marcaModelo, idCategoria, estado, costoMin, costoMax, Pageable.unpaged());

        // NOTA: Por ahora simulamos al usuario solicitante.
        // En la siguiente fase, extraeremos este dato automáticamente del Token JWT de Spring Security.
        String usuarioSolicitante = "usuario_audit";

        ReporteResponseDTO response = reporteService.generarReporteZipBase64(resultados.getContent(), usuarioSolicitante);

        return ResponseEntity.ok(response);
    }

}