package com.financeflow.backend.controller;

import com.financeflow.backend.dto.ReceitaRequest;
import com.financeflow.backend.dto.ReceitaResponse;
import com.financeflow.backend.service.ReceitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/receitas")
@Tag(name = "Receitas", description = "Endpoints para controle de receitas financeiras")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @GetMapping
    @Operation(summary = "Obter listagem de receitas filtrada e paginada", description = "Suporta busca por descrição, filtros de categoria, faixa de valor, intervalo de datas e paginação.")
    public ResponseEntity<Page<ReceitaResponse>> getReceitas(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal valMin,
            @RequestParam(required = false) BigDecimal valMax,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "data") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(receitaService.getReceitas(search, categoryId, valMin, valMax, start, end, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar receita específica por ID")
    public ResponseEntity<ReceitaResponse> getReceitaById(@PathVariable Long id) {
        return ResponseEntity.ok(receitaService.getReceitaById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar uma nova receita")
    public ResponseEntity<ReceitaResponse> createReceita(@Valid @RequestBody ReceitaRequest request) {
        ReceitaResponse response = receitaService.createReceita(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar dados de uma receita existente")
    public ResponseEntity<ReceitaResponse> updateReceita(
            @PathVariable Long id,
            @Valid @RequestBody ReceitaRequest request
    ) {
        return ResponseEntity.ok(receitaService.updateReceita(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uma receita")
    public ResponseEntity<Void> deleteReceita(@PathVariable Long id) {
        receitaService.deleteReceita(id);
        return ResponseEntity.noContent().build();
    }
}
