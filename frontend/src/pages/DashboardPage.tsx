import { useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import {
  Wallet,
  TrendingUp,
  TrendingDown,
  PiggyBank,
  Upload,
  FileDown,
  Receipt,
  ArrowDownLeft,
  ArrowUpRight,
} from 'lucide-react'
import { Card, Spinner, EmptyState, Button, Badge, cn } from '../components/ui'
import { GastosPorCategoriaPie, ComparativoMensalLine, EvolucaoSaldoLine, GastosMensaisBar } from '../components/charts'
import { ImportModal } from '../components/ImportModal'
import { api, getErrorMessage } from '../lib/api'
import type { DashboardResponse } from '../types'
import { formatCurrency, formatDate, periodFromKey } from '../lib/format'

const PERIODS = [
  { key: 'hoje', label: 'Hoje' },
  { key: 'semana', label: 'Esta semana' },
  { key: 'mes', label: 'Este mês' },
  { key: 'ano', label: 'Este ano' },
  { key: '30dias', label: 'Últimos 30 dias' },
  { key: '12meses', label: 'Últimos 12 meses' },
  { key: 'custom', label: 'Personalizado' },
]

function KpiCard({
  title,
  value,
  icon,
  accent,
  positive,
}: {
  title: string
  value: string
  icon: ReactNode
  accent: string
  positive?: boolean
}) {
  return (
    <Card className="p-5 animate-slide-up">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium uppercase tracking-wide text-slate-500 dark:text-slate-400">
            {title}
          </p>
          <p
            className={cn(
              'mt-2 text-2xl font-bold',
              positive === undefined
                ? 'text-slate-900 dark:text-white'
                : positive
                  ? 'text-emerald-600 dark:text-emerald-400'
                  : 'text-red-500 dark:text-red-400',
            )}
          >
            {value}
          </p>
        </div>
        <div className={cn('flex h-11 w-11 items-center justify-center rounded-2xl text-white shadow-lg', accent)}>
          {icon}
        </div>
      </div>
    </Card>
  )
}

export function DashboardPage() {
  const [data, setData] = useState<DashboardResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [period, setPeriod] = useState('mes')
  const [customStart, setCustomStart] = useState('')
  const [customEnd, setCustomEnd] = useState('')
  const [importOpen, setImportOpen] = useState(false)

  const periodRange = useMemo(() => {
    if (period !== 'custom') return periodFromKey(period)
    return {
      start: customStart || periodFromKey('mes').start,
      end: customEnd || periodFromKey('mes').end,
    }
  }, [period, customStart, customEnd])

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const { data } = await api.get<DashboardResponse>('/dashboard', {
        params: { start: periodRange.start, end: periodRange.end },
      })
      setData(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }, [periodRange])

  useEffect(() => {
    load()
  }, [load])

  const exportPdf = () => {
    const base = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
    const params = new URLSearchParams({ start: periodRange.start, end: periodRange.end })
    window.open(`${base}/import-export/export/pdf?${params}`, '_blank')
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap gap-1.5">
          {PERIODS.map((p) => (
            <button
              key={p.key}
              onClick={() => setPeriod(p.key)}
              className={cn(
                'rounded-xl px-3.5 py-2 text-sm font-medium transition-colors',
                period === p.key
                  ? 'bg-brand-600 text-white shadow-sm shadow-brand-600/30'
                  : 'bg-white text-slate-600 hover:bg-slate-100 dark:bg-slate-900 dark:text-slate-300 dark:hover:bg-slate-800',
              )}
            >
              {p.label}
            </button>
          ))}
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" onClick={() => setImportOpen(true)}>
            <Upload className="h-4 w-4" />
            Importar CSV
          </Button>
          <Button variant="outline" size="sm" onClick={exportPdf}>
            <FileDown className="h-4 w-4" />
            Exportar PDF
          </Button>
        </div>
      </div>

      {period === 'custom' && (
        <Card className="flex flex-wrap items-end gap-3 p-4">
          <input
            type="date"
            value={customStart}
            onChange={(e) => setCustomStart(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100"
          />
          <span className="pb-2.5 text-slate-400">até</span>
          <input
            type="date"
            value={customEnd}
            onChange={(e) => setCustomEnd(e.target.value)}
            className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm dark:border-slate-700 dark:bg-slate-900 dark:text-slate-100"
          />
        </Card>
      )}

      {loading && !data && (
        <div className="flex justify-center py-24">
          <Spinner />
        </div>
      )}

      {error && (
        <Card className="p-8 text-center text-sm text-red-500">{error}</Card>
      )}

      {data && (
        <>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <KpiCard
              title="Saldo atual"
              value={formatCurrency(data.saldoAtual)}
              icon={<Wallet className="h-5 w-5" />}
              accent="bg-gradient-to-br from-emerald-500 to-teal-600 shadow-emerald-600/30"
              positive={data.saldoAtual >= 0}
            />
            <KpiCard
              title="Receitas do período"
              value={formatCurrency(data.totalReceitas)}
              icon={<TrendingUp className="h-5 w-5" />}
              accent="bg-gradient-to-br from-brand-500 to-emerald-600 shadow-brand-600/30"
            />
            <KpiCard
              title="Despesas do período"
              value={formatCurrency(data.totalDespesas)}
              icon={<TrendingDown className="h-5 w-5" />}
              accent="bg-gradient-to-br from-rose-500 to-red-600 shadow-red-600/30"
              positive={false}
            />
            <KpiCard
              title="Economia do período"
              value={formatCurrency(data.economiaMes)}
              icon={<PiggyBank className="h-5 w-5" />}
              accent="bg-gradient-to-br from-sky-500 to-indigo-600 shadow-indigo-600/30"
              positive={data.economiaMes >= 0}
            />
          </div>

          <Card className="grid grid-cols-1 gap-4 p-4 sm:grid-cols-2 xl:grid-cols-4">
            <div className="text-center">
              <p className="text-xs text-slate-500 dark:text-slate-400">Média de gastos mensais</p>
              <p className="mt-1 font-semibold text-slate-900 dark:text-white">
                {formatCurrency(data.mediaGastosMensais)}
              </p>
            </div>
            <div className="text-center">
              <p className="text-xs text-slate-500 dark:text-slate-400">Maior gasto</p>
              <p className="mt-1 font-semibold text-slate-900 dark:text-white">
                {data.categoriaMaiorGasto} · {formatCurrency(data.valorMaiorGasto)}
              </p>
            </div>
            <div className="text-center">
              <p className="text-xs text-slate-500 dark:text-slate-400">Maior receita</p>
              <p className="mt-1 font-semibold text-slate-900 dark:text-white">
                {data.categoriaMaiorReceita} · {formatCurrency(data.valorMaiorReceita)}
              </p>
            </div>
            <div className="text-center">
              <p className="text-xs text-slate-500 dark:text-slate-400">Transações no período</p>
              <p className="mt-1 font-semibold text-slate-900 dark:text-white">
                {data.quantidadeTransacoes}
              </p>
            </div>
          </Card>

          <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
            <GastosPorCategoriaPie data={data.gastosPorCategoria} />
            <ComparativoMensalLine data={data.comparativoMensal} />
            <EvolucaoSaldoLine data={data.evolucaoSaldo} />
            <GastosMensaisBar data={data.comparativoMensal} />
          </div>

          <Card className="p-5">
            <h3 className="mb-4 font-semibold text-slate-900 dark:text-white">
              Últimas movimentações
            </h3>
            {data.ultimasMovimentacoes.length === 0 ? (
              <EmptyState
                icon={<Receipt className="h-6 w-6" />}
                title="Nenhuma movimentação no período"
                subtitle="Adicione receitas e despesas para começar"
              />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="text-xs uppercase tracking-wide text-slate-500 dark:text-slate-400">
                    <tr className="border-b border-slate-200 dark:border-slate-800">
                      <th className="pb-3 pr-4 font-medium">Descrição</th>
                      <th className="pb-3 pr-4 font-medium">Categoria</th>
                      <th className="pb-3 pr-4 font-medium">Data</th>
                      <th className="pb-3 text-right font-medium">Valor</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {data.ultimasMovimentacoes.map((t) => (
                      <tr key={`${t.tipo}-${t.id}`}>
                        <td className="py-3 pr-4">
                          <div className="flex items-center gap-3">
                            <div
                              className={cn(
                                'flex h-8 w-8 items-center justify-center rounded-xl',
                                t.tipo === 'RECEITA'
                                  ? 'bg-emerald-100 text-emerald-600 dark:bg-emerald-500/15 dark:text-emerald-400'
                                  : 'bg-red-100 text-red-500 dark:bg-red-500/15 dark:text-red-400',
                              )}
                            >
                              {t.tipo === 'RECEITA' ? (
                                <ArrowUpRight className="h-4 w-4" />
                              ) : (
                                <ArrowDownLeft className="h-4 w-4" />
                              )}
                            </div>
                            <span className="font-medium text-slate-800 dark:text-slate-100">
                              {t.descricao}
                            </span>
                          </div>
                        </td>
                        <td className="py-3 pr-4">
                          <Badge color={t.tipo === 'RECEITA' ? 'brand' : 'slate'}>{t.categoriaNome}</Badge>
                        </td>
                        <td className="py-3 pr-4 text-slate-500 dark:text-slate-400">{formatDate(t.data)}</td>
                        <td
                          className={cn(
                            'py-3 text-right font-semibold',
                            t.tipo === 'RECEITA'
                              ? 'text-emerald-600 dark:text-emerald-400'
                              : 'text-red-500 dark:text-red-400',
                          )}
                        >
                          {t.tipo === 'RECEITA' ? '+' : '-'} {formatCurrency(t.valor)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </>
      )}

      <ImportModal open={importOpen} onClose={() => setImportOpen(false)} onImported={load} />
    </div>
  )
}