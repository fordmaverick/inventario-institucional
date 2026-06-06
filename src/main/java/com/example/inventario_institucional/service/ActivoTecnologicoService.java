package com.example.inventario_institucional.service;

import com.example.inventario_institucional.dto.request.ActivoTecnologicoRequestDTO;
import com.example.inventario_institucional.dto.response.ActivoTecnologicoResponseDTO;
import com.example.inventario_institucional.entity.ActivoTecnologico;
import com.example.inventario_institucional.entity.Categoria;
import com.example.inventario_institucional.exception.BusinessRuleException;
import com.example.inventario_institucional.repository.ActivoTecnologicoRepository;
import com.example.inventario_institucional.repository.CategoriaRepository;
import com.example.inventario_institucional.specification.ActivoTecnologicoSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

@Service
@RequiredArgsConstructor
public class ActivoTecnologicoService {

    private final ActivoTecnologicoRepository activoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public ActivoTecnologicoResponseDTO registrarActivo(ActivoTecnologicoRequestDTO dto) {
        Categoria categoria = categoriaRepository.findById(dto.getIdCategoria())
                .orElseThrow(() -> new EntityNotFoundException("La categoría especificada no existe"));

        ActivoTecnologico activo = ActivoTecnologico.builder()
                .numeroSerie(dto.getNumeroSerie())
                .marcaModelo(dto.getMarcaModelo())
                .estado(dto.getEstado())
                .costoAdquisicion(dto.getCostoAdquisicion())
                .categoria(categoria)
                .folioInventario(generarFolioInventario(categoria.getCodigoPrefijo()))
                .build();

        ActivoTecnologico guardado = activoRepository.save(activo);
        return mapearAResponseDTO(guardado);
    }

    @Transactional
    public ActivoTecnologicoResponseDTO actualizarActivo(String id, ActivoTecnologicoRequestDTO dto) {
        ActivoTecnologico activoExistente = activoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El activo no existe"));

        validarTransicionEstado(activoExistente.getEstado(), dto.getEstado());

        Categoria categoria = categoriaRepository.findById(dto.getIdCategoria())
                .orElseThrow(() -> new EntityNotFoundException("La categoría especificada no existe"));

        activoExistente.setNumeroSerie(dto.getNumeroSerie());
        activoExistente.setMarcaModelo(dto.getMarcaModelo());
        activoExistente.setEstado(dto.getEstado());
        activoExistente.setCostoAdquisicion(dto.getCostoAdquisicion());

        // Si cambia de categoría, se debe regenerar el folio
        if (!activoExistente.getCategoria().getIdCategoria().equals(categoria.getIdCategoria())) {
            activoExistente.setCategoria(categoria);
            activoExistente.setFolioInventario(generarFolioInventario(categoria.getCodigoPrefijo()));
        }

        ActivoTecnologico actualizado = activoRepository.save(activoExistente);
        return mapearAResponseDTO(actualizado);
    }

    // Nuevo método para búsqueda dinámica y paginada
    @Transactional(readOnly = true)
    public Page<ActivoTecnologicoResponseDTO> buscarActivos(
            String numeroSerie, String marcaModelo, Long idCategoria,
            String estado, BigDecimal costoMin, BigDecimal costoMax,
            Pageable pageable) {

        Page<ActivoTecnologico> activos = activoRepository.findAll(
                ActivoTecnologicoSpecification.buildSearchFilter(
                        numeroSerie, marcaModelo, idCategoria, estado, costoMin, costoMax),
                pageable);

        return activos.map(this::mapearAResponseDTO);
    }

    // Regla de Negocio: Generador de Folio [PREFIJO]-[AÑO]-[CONSECUTIVO]
    private String generarFolioInventario(String prefijo) {
        String anoActual = String.valueOf(Year.now().getValue());
        String baseBusqueda = prefijo + "-" + anoActual + "-";

        long cantidadExistente = activoRepository.countByFolioInventarioStartingWith(baseBusqueda);
        long consecutivo = cantidadExistente + 1;

        // Formatea el consecutivo a 3 dígitos (ej. 001)
        return baseBusqueda + String.format("%03d", consecutivo);
    }

    // Regla de Negocio: Máquina de Estados
    private void validarTransicionEstado(String estadoActual, String estadoNuevo) {
        if ("Baja".equalsIgnoreCase(estadoActual) && !"Baja".equalsIgnoreCase(estadoNuevo)) {
            throw new BusinessRuleException("Transición inválida: Un activo en estado 'Baja' no puede cambiar al estado '" + estadoNuevo + "'.");
        }
    }

    // Utilería para mapear Entidad a DTO
    private ActivoTecnologicoResponseDTO mapearAResponseDTO(ActivoTecnologico activo) {
        return ActivoTecnologicoResponseDTO.builder()
                .identificadorTecnico(activo.getIdentificadorTecnico())
                .folioInventario(activo.getFolioInventario())
                .numeroSerie(activo.getNumeroSerie())
                .marcaModelo(activo.getMarcaModelo())
                .estado(activo.getEstado())
                .costoAdquisicion(activo.getCostoAdquisicion())
                .fechaIngreso(activo.getFechaIngreso())
                .nombreCategoria(activo.getCategoria().getNombreCategoria())
                .build();
    }
}