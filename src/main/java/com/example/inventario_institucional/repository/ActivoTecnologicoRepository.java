package com.example.inventario_institucional.repository;

import com.example.inventario_institucional.entity.ActivoTecnologico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // <-- Importar esto
import org.springframework.stereotype.Repository;

@Repository
public interface ActivoTecnologicoRepository extends JpaRepository<ActivoTecnologico, String>,
        JpaSpecificationExecutor<ActivoTecnologico> { // <-- Agregar esto

    // Metodo para ayudar a calcular el consecutivo del folio
    long countByFolioInventarioStartingWith(String prefijoYAno);
}