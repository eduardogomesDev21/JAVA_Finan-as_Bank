package com.financeflow.backend.controller;

import com.financeflow.backend.dto.CategoryRequest;
import com.financeflow.backend.dto.CategoryResponse;
import com.financeflow.backend.entity.CategoryTipo;
import com.financeflow.backend.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categorias", description = "Endpoints para gerenciamento de categorias padrão e personalizadas")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Listar todas as categorias visíveis (padrão do sistema + personalizadas do usuário)")
    public ResponseEntity<List<CategoryResponse>> getCategories() {
        return ResponseEntity.ok(categoryService.getVisibleCategories());
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Listar categorias visíveis por tipo (RECEITA ou DESPESA)")
    public ResponseEntity<List<CategoryResponse>> getCategoriesByTipo(@PathVariable CategoryTipo tipo) {
        return ResponseEntity.ok(categoryService.getVisibleCategoriesByTipo(tipo));
    }

    @PostMapping
    @Operation(summary = "Criar uma nova categoria personalizada")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.createCategory(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma categoria personalizada cadastrada pelo usuário")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uma categoria personalizada", description = "Permite excluir se não estiver vinculada a nenhuma receita ou despesa.")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
