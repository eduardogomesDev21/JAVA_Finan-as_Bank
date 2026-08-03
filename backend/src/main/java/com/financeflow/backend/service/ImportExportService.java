package com.financeflow.backend.service;

import com.financeflow.backend.dto.*;
import com.financeflow.backend.entity.*;
import com.financeflow.backend.exception.BadRequestException;
import com.financeflow.backend.repository.CategoryRepository;
import com.financeflow.backend.repository.DespesaRepository;
import com.financeflow.backend.repository.ReceitaRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.awt.Color;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

@Service
public class ImportExportService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final CategoryRepository categoryRepository;
    private final AuthService authService;
    private final DashboardService dashboardService;
    private final AuditLogService auditLogService;

    public ImportExportService(
            ReceitaRepository receitaRepository,
            DespesaRepository despesaRepository,
            CategoryRepository categoryRepository,
            AuthService authService,
            DashboardService dashboardService,
            AuditLogService auditLogService
    ) {
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.categoryRepository = categoryRepository;
        this.authService = authService;
        this.dashboardService = dashboardService;
        this.auditLogService = auditLogService;
    }

    public byte[] exportReceitasToExcel() throws IOException {
        User user = authService.getAuthenticatedUser();
        List<Receita> receitas = receitaRepository.findAll((root, query, cb) -> cb.equal(root.get("usuario").get("id"), user.getId()));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Receitas");

            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Descrição", "Valor (R$)", "Data", "Categoria"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Receita r : receitas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.getId());
                row.createCell(1).setCellValue(r.getDescricao());
                row.createCell(2).setCellValue(r.getValor().doubleValue());
                row.createCell(3).setCellValue(r.getData().toString());
                row.createCell(4).setCellValue(r.getCategoria().getNome());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            auditLogService.log("EXPORT_EXCEL_RECEITAS", "Excel de receitas exportado", user);
            return out.toByteArray();
        }
    }

    public byte[] exportDespesasToExcel() throws IOException {
        User user = authService.getAuthenticatedUser();
        List<Despesa> despesas = despesaRepository.findAll((root, query, cb) -> cb.equal(root.get("usuario").get("id"), user.getId()));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Despesas");

            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Descrição", "Valor (R$)", "Data", "Categoria"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Despesa d : despesas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(d.getId());
                row.createCell(1).setCellValue(d.getDescricao());
                row.createCell(2).setCellValue(d.getValor().doubleValue());
                row.createCell(3).setCellValue(d.getData().toString());
                row.createCell(4).setCellValue(d.getCategoria().getNome());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            auditLogService.log("EXPORT_EXCEL_DESPESAS", "Excel de despesas exportado", user);
            return out.toByteArray();
        }
    }

    public byte[] exportDashboardToPdf(LocalDate start, LocalDate end) {
        User user = authService.getAuthenticatedUser();
        DashboardResponse dashboard = dashboardService.getDashboardData(start, end);

        Document document = new Document(PageSize.A4, 36, 36, 54, 54);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Paragraph title = new Paragraph("Relatório Financeiro - FinanceFlow", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            com.lowagie.text.Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            document.add(new Paragraph("Gerado para: " + user.getNome() + " (" + user.getEmail() + ")", metaFont));
            document.add(new Paragraph("Período: " + start.toString() + " a " + end.toString(), metaFont));
            document.add(new Paragraph("Data de emissão: " + LocalDate.now().toString(), metaFont));
            document.add(new Paragraph("\n"));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(20);

            com.lowagie.text.Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Color headerBg = new Color(16, 185, 129); // Emerald 500

            String[] kpis = {"Saldo Atual", "Total Receitas", "Total Despesas", "Economia"};
            for (String kpi : kpis) {
                PdfPCell cell = new PdfPCell(new Phrase(kpi, headFont));
                cell.setBackgroundColor(headerBg);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(8);
                table.addCell(cell);
            }

            com.lowagie.text.Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            table.addCell(new PdfPCell(new Phrase("R$ " + dashboard.getSaldoAtual(), cellFont)));
            table.addCell(new PdfPCell(new Phrase("R$ " + dashboard.getTotalReceitas(), cellFont)));
            table.addCell(new PdfPCell(new Phrase("R$ " + dashboard.getTotalDespesas(), cellFont)));
            table.addCell(new PdfPCell(new Phrase("R$ " + dashboard.getEconomiaMes(), cellFont)));
            document.add(table);

            com.lowagie.text.Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            document.add(new Paragraph("Últimas Movimentações", sectionFont));
            document.add(new Paragraph("\n"));

            PdfPTable txTable = new PdfPTable(5);
            txTable.setWidthPercentage(100);
            String[] txHeaders = {"Data", "Descrição", "Valor", "Categoria", "Tipo"};
            for (String h : txHeaders) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setBackgroundColor(Color.GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                txTable.addCell(cell);
            }

            for (TransactionDto tx : dashboard.getUltimasMovimentacoes()) {
                txTable.addCell(new PdfPCell(new Phrase(tx.getData().toString(), cellFont)));
                txTable.addCell(new PdfPCell(new Phrase(tx.getDescricao(), cellFont)));

                com.lowagie.text.Font valFont = FontFactory.getFont(FontFactory.HELVETICA, 10,
                        tx.getTipo() == CategoryTipo.RECEITA ? new Color(16, 185, 129) : new Color(239, 68, 68));
                txTable.addCell(new PdfPCell(new Phrase("R$ " + tx.getValor(), valFont)));
                txTable.addCell(new PdfPCell(new Phrase(tx.getCategoriaNome(), cellFont)));
                txTable.addCell(new PdfPCell(new Phrase(tx.getTipo().toString(), valFont)));
            }
            document.add(txTable);

            document.close();
            auditLogService.log("EXPORT_PDF_DASHBOARD", "PDF de dashboard exportado", user);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BadRequestException("Erro ao gerar relatório em PDF: " + e.getMessage());
        }
    }

    public List<ImportPreviewDto> getImportPreview(MultipartFile file) {
        User user = authService.getAuthenticatedUser();
        List<ImportPreviewDto> previewList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;

            // Simple CSV parser
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (isHeader) {
                    isHeader = false; // skip headers
                    continue;
                }

                // Support comma and semicolon split
                String[] columns = line.split("[,;]");
                if (columns.length < 3) {
                    previewList.add(ImportPreviewDto.builder()
                            .erroMensagem("Linha incompleta: deve conter no mínimo data, descrição e valor")
                            .valida(false)
                            .build());
                    continue;
                }

                String dateStr = columns[0].trim();
                String descStr = columns[1].trim();
                String valStr = columns[2].trim();
                String categoryStr = columns.length >= 4 ? columns[3].trim() : "Outros";
                String tipoStr = columns.length >= 5 ? columns[4].trim() : "";

                ImportPreviewDto.ImportPreviewDtoBuilder builder = ImportPreviewDto.builder()
                        .descricao(descStr)
                        .categoriaNome(categoryStr)
                        .valida(true);
                boolean valida = true;

                // 1. Parse Date
                LocalDate date = null;
                try {
                    date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                } catch (Exception e) {
                    try {
                        date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    } catch (Exception ex) {
                        builder.valida(false).erroMensagem("Data inválida. Use dd/MM/yyyy ou yyyy-MM-dd");
                        valida = false;
                    }
                }
                builder.data(date);

                // 2. Parse Value
                BigDecimal valor = null;
                try {
                    String cleaned = valStr.replace("R$", "").replace(" ", "").trim();
                    if (cleaned.contains(",") && cleaned.contains(".")) {
                        cleaned = cleaned.replace(".", "").replace(",", ".");
                    } else {
                        cleaned = cleaned.replace(",", ".");
                    }
                    valor = new BigDecimal(cleaned);
                } catch (Exception e) {
                    builder.valida(false).erroMensagem("Valor numérico inválido: use formato numérico (ex.: 1500,00 ou 1.500,00)");
                    valida = false;
                }
                builder.valor(valor);

                // 3. Auto-detect type (Revenue/Expense)
                CategoryTipo tipo = null;
                if (valida && valor != null) {
                    if (!tipoStr.isEmpty()) {
                        try {
                            tipo = CategoryTipo.valueOf(tipoStr.toUpperCase());
                        } catch (IllegalArgumentException e) {
                            builder.valida(false).erroMensagem("Tipo inválido. Deve ser RECEITA ou DESPESA");
                            valida = false;
                        }
                    } else {
                        // Auto-detect by sign: positive = RECEITA, negative = DESPESA
                        if (valor.compareTo(BigDecimal.ZERO) >= 0) {
                            tipo = CategoryTipo.RECEITA;
                        } else {
                            tipo = CategoryTipo.DESPESA;
                            builder.valor(valor.negate()); // store as positive
                        }
                    }
                }
                builder.tipo(tipo);

                previewList.add(builder.build());
            }
        } catch (Exception e) {
            throw new BadRequestException("Erro ao processar arquivo CSV: " + e.getMessage());
        }

        return previewList;
    }

    @Transactional
    public ImportReportDto commitImport(List<ImportPreviewDto> transactions) {
        User user = authService.getAuthenticatedUser();
        int total = transactions.size();
        int success = 0;
        int failures = 0;

        List<Category> userCategories = categoryRepository.findAllVisibleToUser(user.getId());

        for (ImportPreviewDto item : transactions) {
            if (!item.isValida()) {
                failures++;
                continue;
            }

            try {
                // Find or map Category
                Category category = userCategories.stream()
                        .filter(c -> c.getNome().equalsIgnoreCase(item.getCategoriaNome()) && c.getTipo() == item.getTipo())
                        .findFirst()
                        .orElse(null);

                // If not found, look up standard defaults, or map to 'Outros'
                if (category == null) {
                    category = userCategories.stream()
                            .filter(c -> c.getNome().equalsIgnoreCase("Outros") && c.getTipo() == item.getTipo())
                            .findFirst()
                            .orElse(null);
                }

                // If still null, create Category
                if (category == null) {
                    category = Category.builder()
                            .nome("Outros")
                            .tipo(item.getTipo())
                            .user(null) // system default
                            .build();
                    category = categoryRepository.save(category);
                }

                if (item.getTipo() == CategoryTipo.RECEITA) {
                    Receita receita = Receita.builder()
                            .descricao(item.getDescricao())
                            .valor(item.getValor())
                            .data(item.getData())
                            .categoria(category)
                            .usuario(user)
                            .build();
                    receitaRepository.save(receita);
                } else {
                    Despesa despesa = Despesa.builder()
                            .descricao(item.getDescricao())
                            .valor(item.getValor())
                            .data(item.getData())
                            .categoria(category)
                            .usuario(user)
                            .build();
                    despesaRepository.save(despesa);
                }

                success++;
            } catch (Exception e) {
                failures++;
            }
        }

        auditLogService.log("IMPORT_CSV", "Importação de transações concluída. Sucesso: " + success + ", Falhas: " + failures, user);

        return ImportReportDto.builder()
                .totalLinhas(total)
                .sucessos(success)
                .falhas(failures)
                .build();
    }
}
