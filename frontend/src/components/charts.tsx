import type { ReactNode } from 'react'
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  Legend,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  BarChart,
  Bar,
} from 'recharts'
import type { ChartData, DailyEvolution, MonthlyComparison } from '../types'
import { formatCurrency, formatDate } from '../lib/format'
import { useTheme } from '../context/ThemeContext'
import { Card } from './ui'

const PIE_COLORS = ['#10b981', '#059669', '#0d9488', '#14b8a6', '#84cc16', '#f59e0b', '#f97316', '#ef4444', '#8b5cf6', '#64748b']

function ChartCard({ title, subtitle, children }: { title: string; subtitle?: string; children: ReactNode }) {
  return (
    <Card className="p-5">
      <div className="mb-4">
        <h3 className="font-semibold text-slate-900 dark:text-white">{title}</h3>
        {subtitle && <p className="text-xs text-slate-500 dark:text-slate-400">{subtitle}</p>}
      </div>
      <div className="h-64">{children}</div>
    </Card>
  )
}

function axisColor(dark: boolean) {
  return dark ? '#94a3b8' : '#64748b'
}

function gridColor(dark: boolean) {
  return dark ? '#334155' : '#e2e8f0'
}

function CurrencyTooltip({ active, payload, label }: { active?: boolean; payload?: Array<{ name: string; value: number; color?: string }>; label?: string }) {
  if (!active || !payload?.length) return null
  return (
    <div className="rounded-xl border border-slate-200 bg-white/95 px-3 py-2 text-xs shadow-lg backdrop-blur dark:border-slate-700 dark:bg-slate-900/95">
      {label && <p className="mb-1 font-medium text-slate-700 dark:text-slate-200">{label}</p>}
      {payload.map((entry, i) => (
        <p key={i} className="flex items-center gap-2 text-slate-600 dark:text-slate-300">
          <span className="h-2 w-2 rounded-full" style={{ background: entry.color ?? '#10b981' }} />
          {entry.name}: <span className="font-semibold">{formatCurrency(entry.value)}</span>
        </p>
      ))}
    </div>
  )
}

export function GastosPorCategoriaPie({ data }: { data: ChartData[] }) {
  return (
    <ChartCard title="Gastos por categoria" subtitle="Distribuição no período selecionado">
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie data={data} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={3}>
            {data.map((_, i) => (
              <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
            ))}
          </Pie>
          <Tooltip content={<CurrencyTooltip />} />
          <Legend wrapperStyle={{ fontSize: 12 }} />
        </PieChart>
      </ResponsiveContainer>
    </ChartCard>
  )
}

export function ComparativoMensalLine({ data }: { data: MonthlyComparison[] }) {
  const { dark } = useTheme()
  return (
    <ChartCard title="Receitas x Despesas" subtitle="Comparativo dos últimos 6 meses">
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={data} margin={{ top: 5, right: 10, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke={gridColor(dark)} vertical={false} />
          <XAxis dataKey="mes" tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} />
          <YAxis tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} tickFormatter={(v: number) => formatCurrency(v)} width={90} />
          <Tooltip content={<CurrencyTooltip />} />
          <Legend wrapperStyle={{ fontSize: 12 }} />
          <Line type="monotone" dataKey="receitas" name="Receitas" stroke="#10b981" strokeWidth={2.5} dot={false} />
          <Line type="monotone" dataKey="despesas" name="Despesas" stroke="#f43f5e" strokeWidth={2.5} dot={false} />
        </LineChart>
      </ResponsiveContainer>
    </ChartCard>
  )
}

export function EvolucaoSaldoLine({ data }: { data: DailyEvolution[] }) {
  const { dark } = useTheme()
  return (
    <ChartCard title="Evolução do saldo" subtitle="Saldo acumulado no período">
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={data} margin={{ top: 5, right: 10, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke={gridColor(dark)} vertical={false} />
          <XAxis
            dataKey="data"
            tick={{ fill: axisColor(dark), fontSize: 12 }}
            axisLine={false}
            tickLine={false}
            tickFormatter={(v: string) => formatDate(v)}
            minTickGap={40}
          />
          <YAxis tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} tickFormatter={(v: number) => formatCurrency(v)} width={90} />
          <Tooltip content={<CurrencyTooltip />} labelFormatter={(label) => formatDate(String(label))} />
          <Line type="monotone" dataKey="saldoAcumulado" name="Saldo" stroke="#10b981" strokeWidth={2.5} dot={false} />
        </LineChart>
      </ResponsiveContainer>
    </ChartCard>
  )
}

export function GastosMensaisBar({ data }: { data: MonthlyComparison[] }) {
  const { dark } = useTheme()
  return (
    <ChartCard title="Gastos mensais" subtitle="Despesas dos últimos 6 meses">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={data} margin={{ top: 5, right: 10, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke={gridColor(dark)} vertical={false} />
          <XAxis dataKey="mes" tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} />
          <YAxis tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} tickFormatter={(v: number) => formatCurrency(v)} width={90} />
          <Tooltip content={<CurrencyTooltip />} cursor={{ fill: dark ? '#1e293b' : '#f1f5f9' }} />
          <Bar dataKey="despesas" name="Despesas" fill="#10b981" radius={[6, 6, 0, 0]} maxBarSize={40} />
        </BarChart>
      </ResponsiveContainer>
    </ChartCard>
  )
}

export function ReceitasPorCategoriaBar({ data }: { data: ChartData[] }) {
  const { dark } = useTheme()
  return (
    <ChartCard title="Receitas por categoria" subtitle="Comparação no período selecionado">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={data} layout="vertical" margin={{ top: 5, right: 15, left: 10, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke={gridColor(dark)} horizontal={false} />
          <XAxis type="number" tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} tickFormatter={(v: number) => formatCurrency(v)} />
          <YAxis type="category" dataKey="name" tick={{ fill: axisColor(dark), fontSize: 12 }} axisLine={false} tickLine={false} width={110} />
          <Tooltip content={<CurrencyTooltip />} cursor={{ fill: dark ? '#1e293b' : '#f1f5f9' }} />
          <Bar dataKey="value" name="Receitas" fill="#0d9488" radius={[0, 6, 6, 0]} maxBarSize={22} />
        </BarChart>
      </ResponsiveContainer>
    </ChartCard>
  )
}
