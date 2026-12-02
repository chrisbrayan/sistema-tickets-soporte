package com.utp.sistema_tickets.controller;

import com.utp.sistema_tickets.dto.CategoriaResponse;
import com.utp.sistema_tickets.dto.CategoriaRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.utp.sistema_tickets.service.CategoriaService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Consulta de categorías para usuarios autenticados y mantenimiento exclusivo de ADMIN.")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Disponible para USUARIO, TECNICO y ADMIN.")
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(categoriaService.listar().stream()
                .map(CategoriaResponse::from)
                .toList());
    }

    @PostMapping
    @Operation(summary = "Crear categoría", description = "Disponible solo para ADMIN.")
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoriaResponse.from(categoriaService.crear(
                        request.getNombre(), request.getDescripcion())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría", description = "Disponible solo para ADMIN.")
    public ResponseEntity<CategoriaResponse> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.ok(CategoriaResponse.from(categoriaService.actualizar(
                id, request.getNombre(), request.getDescripcion())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría", description = "Disponible solo para ADMIN.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
