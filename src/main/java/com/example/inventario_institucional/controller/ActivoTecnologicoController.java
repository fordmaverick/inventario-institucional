package com.example.inventario_institucional.controller;

import com.example.inventario_institucional.dto.request.ActivoTecnologicoRequestDTO;
import com.example.inventario_institucional.dto.response.ActivoTecnologicoResponseDTO;
import com.example.inventario_institucional.dto.response.ReporteResponseDTO;
import com.example.inventario_institucional.service.ActivoTecnologicoService;
import com.example.inventario_institucional.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Activos Tecnológicos", description = "Endpoints para la gestión de activos fijos, auditoría y reportes institucionales")
public class ActivoTecnologicoController {

    private final ActivoTecnologicoService activoService;
    private final ReporteService reporteService;

    // Endpoint para el registro de nuevos activos
    @PostMapping
    @Operation(summary = "Registrar nuevo activo", description = "Crea un registro de activo fijo, generando automáticamente su folio institucional.")
    public ResponseEntity<ActivoTecnologicoResponseDTO> registrarActivo(
            @Valid @RequestBody ActivoTecnologicoRequestDTO dto) {
        ActivoTecnologicoResponseDTO response = activoService.registrarActivo(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Endpoint para la actualización de activos existentes
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar activo", description = "Actualiza un activo existente. Valida reglas de estado (Baja) y unicidad de serie.")
    public ResponseEntity<ActivoTecnologicoResponseDTO> actualizarActivo(
            @PathVariable String id,
            @Valid @RequestBody ActivoTecnologicoRequestDTO dto) {
        ActivoTecnologicoResponseDTO response = activoService.actualizarActivo(id, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Descargar reporte ZIP", description = "Genera un archivo comprimido de los activos filtrados, auditado por el usuario actual.")
    public ResponseEntity<ActivoTecnologicoResponseDTO> obtenerPorId(@PathVariable String id) {
        // Llama al servicio para buscar el activo por su ID (UUID)
        ActivoTecnologicoResponseDTO activo = activoService.obtenerPorId(id);
        return ResponseEntity.ok(activo);
    }
    // Endpoint para consultas y búsqueda dinámica con paginación y ordenamiento.
    @GetMapping
    public ResponseEntity<Page<ActivoTecnologicoResponseDTO>> buscarActivos(
            @RequestParam(required = false) String numeroSerie,
            @RequestParam(required = false) String marcaModelo,
            @RequestParam(required = false) Long idCategoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) BigDecimal costoMin,
            @RequestParam(required = false) BigDecimal costoMax,
            // Configuración por defecto si el frontend no envía nada
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "folioInventario") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        // 1. Construir el ordenamiento dinámico
        org.springframework.data.domain.Sort sort = sortDir.equalsIgnoreCase("desc")
                ? org.springframework.data.domain.Sort.by(sortBy).descending()
                : org.springframework.data.domain.Sort.by(sortBy).ascending();

        // 2. Crear el objeto Pageable con paginación y ordenamiento combinados
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(page, size, sort);

        // 3. Invocar al servicio pasando el objeto estructurado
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
            @RequestParam(required = false) BigDecimal costoMax,
            java.security.Principal principal) { // <-- INYECTAMOS EL PRINCIPAL DE SPRING SECURITY

        // 1. Extraemos todos los registros que coincidan con los filtros dinámicos (Sin paginar)
        Page<ActivoTecnologicoResponseDTO> resultados = activoService.buscarActivos(
                numeroSerie, marcaModelo, idCategoria, estado, costoMin, costoMax, Pageable.unpaged());

        // 2. EXTRAÍMOS EL USUARIO REAL DEL TOKEN:
        // Si por alguna razón el contexto de seguridad está vacío en desarrollo,
        // usamos "SISTEMA_AUDIT" como respaldo para que nunca truene.
        String usuarioSolicitante = (principal != null) ? principal.getName() : "SISTEMA_AUDIT";

        // 3. Generamos el DTO con el ZIP en Base64
        ReporteResponseDTO response = reporteService.generarReporteZipBase64(resultados.getContent(), usuarioSolicitante);

        return ResponseEntity.ok(response);
    }

}