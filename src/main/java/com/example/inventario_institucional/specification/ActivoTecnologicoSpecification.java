package com.example.inventario_institucional.specification;

import com.example.inventario_institucional.entity.ActivoTecnologico;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ActivoTecnologicoSpecification {

    public static Specification<ActivoTecnologico> buildSearchFilter(
            String numeroSerie, String marcaModelo, Long idCategoria,
            String estado, BigDecimal costoMin, BigDecimal costoMax) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (numeroSerie != null && !numeroSerie.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("numeroSerie")),
                        "%" + numeroSerie.toLowerCase() + "%"));
            }

            if (marcaModelo != null && !marcaModelo.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("marcaModelo")),
                        "%" + marcaModelo.toLowerCase() + "%"));
            }

            if (idCategoria != null) {
                predicates.add(criteriaBuilder.equal(root.get("categoria").get("idCategoria"), idCategoria));
            }

            // BLINDAJE: Evita filtrar por la etiqueta por defecto del combobox del Frontend
            if (estado != null && !estado.isEmpty() && !estado.contains("--")) {
                predicates.add(criteriaBuilder.equal(root.get("estado"), estado));
            }

            if (costoMin != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("costoAdquisicion"), costoMin));
            }

            if (costoMax != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("costoAdquisicion"), costoMax));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}