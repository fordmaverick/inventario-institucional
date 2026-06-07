package com.example.inventario_institucional.service;

import com.example.inventario_institucional.dto.response.CategoriaResponseDTO;
import com.example.inventario_institucional.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(categoria -> CategoriaResponseDTO.builder()
                        .idCategoria(categoria.getIdCategoria())
                        .nombreCategoria(categoria.getNombreCategoria())
                        .codigoPrefijo(categoria.getCodigoPrefijo())
                        .build())
                .collect(Collectors.toList());
    }
}