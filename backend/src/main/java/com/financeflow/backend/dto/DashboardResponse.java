package com.financeflow.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    private BigDecimal saldoAtual;
    private BigDecimal totalReceitas;
    private BigDecimal totalDespesas;
    private BigDecimal economiaMes;
    private BigDecimal mediaGastosMensais;
    private String categoriaMaiorGasto;
    private BigDecimal valorMaiorGasto;
    private String categoriaMaiorReceita;
    private BigDecimal valorMaiorReceita;
    private Long quantidadeTransacoes;
    private List<TransactionDto> ultimasMovimentacoes;
    
    private List<ChartDataDto> gastosPorCategoria;
    private List<ChartDataDto> receitasPorCategoria;
    private List<MonthlyComparisonDto> comparativoMensal;
    private List<DailyEvolutionDto> evolucaoSaldo;
}
