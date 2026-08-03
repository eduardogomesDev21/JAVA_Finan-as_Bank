package com.financeflow.backend.controller;

import com.financeflow.backend.dto.DespesaRequest;
import com.financeflow.backend.dto.DespesaResponse;
import com.financeflow.backend.service.DespesaService;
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
@RequestMapping("/api/despesas")
@Tag(name = "Despesas", description = "Endpoints para controle de despesas financeiras")
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @GetMapping
    @Operation(summary = "Obter listagem de despesas filtrada e paginada", description = "Suporta busca por descrição, filtros de categoria, faixa de valor, intervalo de datas e paginação.")
    public ResponseEntity<Page<DespesaResponse>> getDespesas(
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
        return ResponseEntity.ok(despesaService.getDespesas(search, categoryId, valMin, valMax, start, end, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar despesa específica por ID")
    public ResponseEntity<DespesaResponse> getDespesaById(@PathVariable Long id) {
        return ResponseEntity.ok(despesaService.getDespesaById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar uma nova despesa")
    public ResponseEntity<DespesaResponse> createDespesa(@Valid @RequestBody DespesaRequest request) {
        DespesaResponse response = despesaService.createDespesa(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar dados de uma despesa existente")
    public ResponseEntity<DespesaResponse> updateDespesa(
            @PathVariable Long id,
            @Valid @RequestBody DespesaRequest request
    ) {
        return ResponseEntity.ok(despesaService.updateDespesa(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uma despesa")
    public ResponseEntity<Void> deleteDespesa(@PathVariable Long id) {
        despesaService.deleteDespesa(id);
        return ResponseEntity.noContent().build();
    }
}
