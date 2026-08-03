package com.financeflow.backend.controller;

import com.financeflow.backend.dto.ImportPreviewDto;
import com.financeflow.backend.dto.ImportReportDto;
import com.financeflow.backend.service.ImportExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@RestController
@RequestMapping("/api/import-export")
@Tag(name = "Importação e Exportação", description = "Endpoints para importação de CSVs e exportação de planilhas Excel e relatórios PDF")
public class ImportExportController {

    private final ImportExportService importExportService;

    public ImportExportController(ImportExportService importExportService) {
        this.importExportService = importExportService;
    }

    @GetMapping("/export/receitas")
    @Operation(summary = "Exportar receitas cadastradas para planilha Excel (.xlsx)")
    public ResponseEntity<byte[]> exportReceitas() throws IOException {
        byte[] excelBytes = importExportService.exportReceitasToExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=receitas.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }

    @GetMapping("/export/despesas")
    @Operation(summary = "Exportar despesas cadastradas para planilha Excel (.xlsx)")
    public ResponseEntity<byte[]> exportDespesas() throws IOException {
        byte[] excelBytes = importExportService.exportDespesasToExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=despesas.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Exportar PDF completo do dashboard", description = "Gera um relatório consolidado com tabelas de movimentações e estatísticas no período.")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        if (start == null) {
            start = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        }
        if (end == null) {
            end = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        }
        byte[] pdfBytes = importExportService.exportDashboardToPdf(start, end);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio-financeiro.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping(value = "/import/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Gerar pré-visualização de linhas a partir de arquivo CSV", description = "Lê e valida o arquivo CSV enviado, retornando um sumário de prévia antes de efetivar a persistência.")
    public ResponseEntity<List<ImportPreviewDto>> importPreview(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(importExportService.getImportPreview(file));
    }

    @PostMapping("/import/commit")
    @Operation(summary = "Confirmar importação de transações pré-visualizadas")
    public ResponseEntity<ImportReportDto> importCommit(@RequestBody List<ImportPreviewDto> transactions) {
        return ResponseEntity.ok(importExportService.commitImport(transactions));
    }
}
