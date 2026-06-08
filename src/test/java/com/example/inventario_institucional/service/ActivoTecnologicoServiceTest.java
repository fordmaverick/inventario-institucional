package com.example.inventario_institucional.service;

import com.example.inventario_institucional.dto.request.ActivoTecnologicoRequestDTO;
import com.example.inventario_institucional.dto.response.ActivoTecnologicoResponseDTO;
import com.example.inventario_institucional.entity.ActivoTecnologico;
import com.example.inventario_institucional.entity.Categoria;
import com.example.inventario_institucional.exception.BusinessRuleException;
import com.example.inventario_institucional.repository.ActivoTecnologicoRepository;
import com.example.inventario_institucional.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivoTecnologicoServiceTest {

    @Mock
    private ActivoTecnologicoRepository activoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ActivoTecnologicoService activoService;

    private Categoria categoriaMock;
    private ActivoTecnologicoRequestDTO requestDTOMock;
    private ActivoTecnologico entityMock;

    @BeforeEach
    void setUp() {
        // 1. Instanciamos la categoría usando su Builder real
        categoriaMock = Categoria.builder()
                .idCategoria(1L)
                .nombreCategoria("Cómputo")
                .codigoPrefijo("CMP")
                .build();

        // 2. Creamos el DTO de entrada simulando los datos capturados desde el Formulario
        requestDTOMock = new ActivoTecnologicoRequestDTO();
        requestDTOMock.setNumeroSerie("SN-IMSS-2026-TEST");
        requestDTOMock.setMarcaModelo("Dell Latitude 5440");
        requestDTOMock.setEstado("Disponible");
        requestDTOMock.setCostoAdquisicion(new BigDecimal("19800.00"));
        requestDTOMock.setIdCategoria(1L);

        // 3. Creamos la entidad que se espera que devuelva el repositorio al guardar
        String anoActual = String.valueOf(Year.now().getValue());
        entityMock = ActivoTecnologico.builder()
                .identificadorTecnico("uuid-test-126")
                .folioInventario("CMP-" + anoActual + "-001")
                .numeroSerie("SN-IMSS-2026-TEST")
                .marcaModelo("Dell Latitude 5440")
                .costoAdquisicion(new BigDecimal("19800.00"))
                .estado("Disponible")
                .categoria(categoriaMock)
                .build();
    }

    @Test
    void registrarActivo_EscenarioExitoso() {
        // Arrange
        String anoActual = String.valueOf(Year.now().getValue());
        String baseBusquedaFolio = "CMP-" + anoActual + "-";

        when(activoRepository.existsByNumeroSerie(requestDTOMock.getNumeroSerie())).thenReturn(false);
        when(categoriaRepository.findById(requestDTOMock.getIdCategoria())).thenReturn(Optional.of(categoriaMock));
        when(activoRepository.countByFolioInventarioStartingWith(baseBusquedaFolio)).thenReturn(0L);
        when(activoRepository.save(any(ActivoTecnologico.class))).thenReturn(entityMock);

        // Act
        ActivoTecnologicoResponseDTO resultado = activoService.registrarActivo(requestDTOMock);

        // Assert
        assertNotNull(resultado);
        assertEquals("Disponible", resultado.getEstado());
        assertEquals("CMP-" + anoActual + "-001", resultado.getFolioInventario());
        assertEquals("SN-IMSS-2026-TEST", resultado.getNumeroSerie());

        verify(activoRepository, times(1)).save(any(ActivoTecnologico.class));
    }

    @Test
    void registrarActivo_Error_NumeroSerieDuplicado() {
        // Arrange
        when(activoRepository.existsByNumeroSerie(requestDTOMock.getNumeroSerie())).thenReturn(true);

        // Act & Assert
        BusinessRuleException excepcion = assertThrows(BusinessRuleException.class, () -> {
            activoService.registrarActivo(requestDTOMock);
        });

        assertTrue(excepcion.getMessage().contains("ya se encuentra registrado en el sistema"));
        verify(activoRepository, never()).save(any(ActivoTecnologico.class));
    }

    @Test
    void registrarActivo_Error_CostoNegativo() {
        // Arrange
        requestDTOMock.setCostoAdquisicion(new BigDecimal("-150.00"));

        // Act & Assert
        BusinessRuleException excepcion = assertThrows(BusinessRuleException.class, () -> {
            activoService.registrarActivo(requestDTOMock);
        });

        assertTrue(excepcion.getMessage().contains("no puede ser un valor negativo"));
        verify(activoRepository, never()).save(any(ActivoTecnologico.class));
    }
}