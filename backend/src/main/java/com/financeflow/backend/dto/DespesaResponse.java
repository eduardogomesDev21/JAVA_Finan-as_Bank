package com.financeflow.backend.dto;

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
public class DespesaResponse {
    private Long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private Long categoriaId;
    private String categoriaNome;
    private Long usuarioId;
}
