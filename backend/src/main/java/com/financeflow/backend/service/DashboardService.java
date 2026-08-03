package com.financeflow.backend.service;

import com.financeflow.backend.dto.*;
import com.financeflow.backend.entity.*;
import com.financeflow.backend.repository.DespesaRepository;
import com.financeflow.backend.repository.ReceitaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DashboardService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final AuthService authService;

    public DashboardService(
            ReceitaRepository receitaRepository,
            DespesaRepository despesaRepository,
            AuthService authService
    ) {
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.authService = authService;
    }

    public DashboardResponse getDashboardData(LocalDate start, LocalDate end) {
        User user = authService.getAuthenticatedUser();

        List<Receita> allReceitas = receitaRepository.findAll((root, query, cb) -> cb.equal(root.get("usuario").get("id"), user.getId()));
        List<Despesa> allDespesas = despesaRepository.findAll((root, query, cb) -> cb.equal(root.get("usuario").get("id"), user.getId()));

        BigDecimal totalAllReceitas = allReceitas.stream().map(Receita::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAllDespesas = allDespesas.stream().map(Despesa::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoAtual = totalAllReceitas.subtract(totalAllDespesas);

        List<Receita> periodReceitas = allReceitas.stream()
                .filter(r -> !r.getData().isBefore(start) && !r.getData().isAfter(end))
                .collect(Collectors.toList());

        List<Despesa> periodDespesas = allDespesas.stream()
                .filter(d -> !d.getData().isBefore(start) && !d.getData().isAfter(end))
                .collect(Collectors.toList());

        BigDecimal totalReceitas = periodReceitas.stream().map(Receita::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDespesas = periodDespesas.stream().map(Despesa::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal economiaMes = totalReceitas.subtract(totalDespesas);

        Map<String, BigDecimal> monthlyExpenses = allDespesas.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getData().getYear() + "-" + String.format("%02d", d.getData().getMonthValue()),
                        Collectors.reducing(BigDecimal.ZERO, Despesa::getValor, BigDecimal::add)
                ));
        BigDecimal mediaGastosMensais = BigDecimal.ZERO;
        if (!monthlyExpenses.isEmpty()) {
            BigDecimal sumExpenses = monthlyExpenses.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            mediaGastosMensais = sumExpenses.divide(BigDecimal.valueOf(monthlyExpenses.size()), 2, java.math.RoundingMode.HALF_UP);
        }

        Map<String, BigDecimal> expensesByCategory = periodDespesas.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getCategoria().getNome(),
                        Collectors.reducing(BigDecimal.ZERO, Despesa::getValor, BigDecimal::add)
                ));

        Map.Entry<String, BigDecimal> maxGasto = expensesByCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        String categoriaMaiorGasto = maxGasto != null ? maxGasto.getKey() : "N/A";
        BigDecimal valorMaiorGasto = maxGasto != null ? maxGasto.getValue() : BigDecimal.ZERO;

        Map<String, BigDecimal> revenuesByCategory = periodReceitas.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCategoria().getNome(),
                        Collectors.reducing(BigDecimal.ZERO, Receita::getValor, BigDecimal::add)
                ));

        Map.Entry<String, BigDecimal> maxReceita = revenuesByCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        String categoriaMaiorReceita = maxReceita != null ? maxReceita.getKey() : "N/A";
        BigDecimal valorMaiorReceita = maxReceita != null ? maxReceita.getValue() : BigDecimal.ZERO;

        long quantidadeTransacoes = periodReceitas.size() + periodDespesas.size();

        List<TransactionDto> ultimasMovimentacoes = Stream.concat(
                periodReceitas.stream().map(r -> TransactionDto.builder()
                        .id(r.getId())
                        .descricao(r.getDescricao())
                        .valor(r.getValor())
                        .data(r.getData())
                        .categoriaNome(r.getCategoria().getNome())
                        .tipo(CategoryTipo.RECEITA)
                        .build()),
                periodDespesas.stream().map(d -> TransactionDto.builder()
                        .id(d.getId())
                        .descricao(d.getDescricao())
                        .valor(d.getValor())
                        .data(d.getData())
                        .categoriaNome(d.getCategoria().getNome())
                        .tipo(CategoryTipo.DESPESA)
                        .build())
        )
        .sorted(Comparator.comparing(TransactionDto::getData).reversed())
        .limit(10)
        .collect(Collectors.toList());

        List<ChartDataDto> gastosPorCategoria = expensesByCategory.entrySet().stream()
                .map(e -> new ChartDataDto(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(ChartDataDto::getValue).reversed())
                .collect(Collectors.toList());

        List<ChartDataDto> receitasPorCategoria = revenuesByCategory.entrySet().stream()
                .map(e -> new ChartDataDto(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(ChartDataDto::getValue).reversed())
                .collect(Collectors.toList());

        List<MonthlyComparisonDto> comparativoMensal = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate targetMonth = today.minusMonths(i);
            String monthLabel = targetMonth.getMonth().getDisplayName(TextStyle.SHORT, new Locale("pt", "BR"));
            if (monthLabel.length() > 0) {
                monthLabel = monthLabel.substring(0, 1).toUpperCase() + monthLabel.substring(1);
            }
            
            int year = targetMonth.getYear();
            int monthVal = targetMonth.getMonthValue();

            BigDecimal monthR = allReceitas.stream()
                    .filter(r -> r.getData().getYear() == year && r.getData().getMonthValue() == monthVal)
                    .map(Receita::getValor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal monthD = allDespesas.stream()
                    .filter(d -> d.getData().getYear() == year && d.getData().getMonthValue() == monthVal)
                    .map(Despesa::getValor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            comparativoMensal.add(new MonthlyComparisonDto(monthLabel, monthR, monthD));
        }

        BigDecimal baselineReceitas = allReceitas.stream()
                .filter(r -> r.getData().isBefore(start))
                .map(Receita::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal baselineDespesas = allDespesas.stream()
                .filter(d -> d.getData().isBefore(start))
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        final BigDecimal[] currentCumulativeBalance = { baselineReceitas.subtract(baselineDespesas) };

        Map<LocalDate, BigDecimal> dailyChanges = Stream.concat(
                periodReceitas.stream().map(r -> new DailyChange(r.getData(), r.getValor())),
                periodDespesas.stream().map(d -> new DailyChange(d.getData(), d.getValor().negate()))
        )
        .collect(Collectors.groupingBy(
                DailyChange::getData,
                Collectors.reducing(BigDecimal.ZERO, DailyChange::getChange, BigDecimal::add)
        ));

        List<DailyEvolutionDto> evolucaoSaldo = new ArrayList<>();
        long daysCount = ChronoUnit.DAYS.between(start, end);
        long step = Math.max(1, daysCount / 60);

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            BigDecimal change = dailyChanges.getOrDefault(date, BigDecimal.ZERO);
            currentCumulativeBalance[0] = currentCumulativeBalance[0].add(change);
            
            if (ChronoUnit.DAYS.between(start, date) % step == 0 || date.equals(end)) {
                evolucaoSaldo.add(new DailyEvolutionDto(date, currentCumulativeBalance[0]));
            }
        }

        return DashboardResponse.builder()
                .saldoAtual(saldoAtual)
                .totalReceitas(totalReceitas)
                .totalDespesas(totalDespesas)
                .economiaMes(economiaMes)
                .mediaGastosMensais(mediaGastosMensais)
                .categoriaMaiorGasto(categoriaMaiorGasto)
                .valorMaiorGasto(valorMaiorGasto)
                .categoriaMaiorReceita(categoriaMaiorReceita)
                .valorMaiorReceita(valorMaiorReceita)
                .quantidadeTransacoes(quantidadeTransacoes)
                .ultimasMovimentacoes(ultimasMovimentacoes)
                .gastosPorCategoria(gastosPorCategoria)
                .receitasPorCategoria(receitasPorCategoria)
                .comparativoMensal(comparativoMensal)
                .evolucaoSaldo(evolucaoSaldo)
                .build();
    }

    private static class DailyChange {
        private final LocalDate data;
        private final BigDecimal change;

        public DailyChange(LocalDate data, BigDecimal change) {
            this.data = data;
            this.change = change;
        }

        public LocalDate getData() { return data; }
        public BigDecimal getChange() { return change; }
    }
}
