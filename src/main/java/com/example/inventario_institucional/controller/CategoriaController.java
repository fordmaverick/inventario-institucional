package com.example.inventario_institucional.controller;

import com.example.inventario_institucional.dto.response.CategoriaResponseDTO;
import com.example.inventario_institucional.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias") // Se alinea con la ruta que configuraste en Axios
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Permite que React se conecte sin problemas de CORS
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> obtenerCategorias() {
        List<CategoriaResponseDTO> categorias = categoriaService.listarTodas();
        return ResponseEntity.ok(categorias);
    }
}