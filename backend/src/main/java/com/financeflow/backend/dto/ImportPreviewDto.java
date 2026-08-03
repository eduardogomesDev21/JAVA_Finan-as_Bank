package com.financeflow.backend.dto;

import com.financeflow.backend.entity.CategoryTipo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportPreviewDto {
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private String categoriaNome;
    private CategoryTipo tipo;
    private boolean valida;
    private String erroMensagem;
}
