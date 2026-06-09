package com.example.inventario_institucional.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "activos_tecnologicos")
public class ActivoTecnologico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "identificador_tecnico", length = 36, updatable = false, nullable = false)
    private String identificadorTecnico;

    @Column(name = "folio_inventario", nullable = false, unique = true, length = 20)
    private String folioInventario;

    @Column(name = "numero_serie", nullable = false, unique = true, length = 100)
    private String numeroSerie;

    @Column(name = "marca_modelo", nullable = false, length = 200)
    private String marcaModelo;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "costo_adquisicion", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoAdquisicion;

    @CreationTimestamp
    @Column(name = "fecha_ingreso", updatable = false)
    private LocalDateTime fechaIngreso;

    // --- Relación con el catálogo maestro (Integridad Referencial) ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    // --- Campos de Auditoría Gubernamental ---

    @Column(name = "creado_por", length = 50)
    private String creadoPor = "SYSTEM";

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "modificado_por", length = 50)
    private String modificadoPor;

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;
}