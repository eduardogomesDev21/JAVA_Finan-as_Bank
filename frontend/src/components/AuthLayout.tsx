import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { Wallet, TrendingUp, TrendingDown, BarChart3 } from 'lucide-react'
import { useTheme } from '../context/ThemeContext'
import { Moon, Sun } from 'lucide-react'

function FeatureItem({ icon, title, text }: { icon: ReactNode; title: string; text: string }) {
  return (
    <div className="flex items-start gap-4">
      <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl bg-white/10 text-white backdrop-blur">
        {icon}
      </div>
      <div>
        <p className="font-medium text-white">{title}</p>
        <p className="text-sm text-white/70">{text}</p>
      </div>
    </div>
  )
}

export function AuthLayout({ children, title, subtitle }: { children: ReactNode; title: string; subtitle: string }) {
  const { dark, toggle } = useTheme()
  return (
    <div className="flex min-h-screen">
      <div className="relative hidden w-1/2 flex-col justify-between overflow-hidden bg-gradient-to-br from-brand-600 via-brand-700 to-slate-900 p-12 lg:flex">
        <div className="absolute -right-32 -top-32 h-96 w-96 rounded-full bg-brand-400/20 blur-3xl" />
        <div className="absolute -bottom-40 -left-24 h-96 w-96 rounded-full bg-teal-400/20 blur-3xl" />
        <div className="relative flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-white/15 text-white backdrop-blur">
            <Wallet className="h-6 w-6" />
          </div>
          <span className="text-xl font-bold text-white">FinanceFlow</span>
        </div>
        <div className="relative max-w-md space-y-8">
          <div>
            <h1 className="text-3xl font-bold leading-tight text-white">
              Controle suas finanças de forma simples e inteligente
            </h1>
            <p className="mt-3 text-white/75">
              Acompanhe receitas, despesas e visualize seus resultados com dashboards poderosos.
            </p>
          </div>
          <div className="space-y-6">
            <FeatureItem
              icon={<TrendingUp className="h-5 w-5" />}
              title="Receitas e Despesas"
              text="Registre e categorize todas as suas movimentações financeiras"
            />
            <FeatureItem
              icon={<BarChart3 className="h-5 w-5" />}
              title="Dashboards interativos"
              text="Gráficos de pizza, barras e linhas para entender seus hábitos de consumo"
            />
            <FeatureItem
              icon={<TrendingDown className="h-5 w-5" />}
              title="Controle total"
              text="Dados 100% privados, protegidos com autenticação JWT"
            />
          </div>
        </div>
        <p className="relative text-sm text-white/50">© FinanceFlow — Projeto Full Stack</p>
      </div>

      <div className="relative flex flex-1 items-center justify-center bg-slate-50 px-6 py-12 dark:bg-slate-950">
        <button
          onClick={toggle}
          className="absolute right-4 top-4 rounded-xl p-2 text-slate-500 transition-colors hover:bg-slate-200 dark:text-slate-300 dark:hover:bg-slate-800"
        >
          {dark ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
        </button>
        <div className="w-full max-w-md animate-slide-up">
          <div className="mb-8 flex items-center gap-2 lg:hidden">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-brand-500 to-brand-700 text-white">
              <Wallet className="h-5 w-5" />
            </div>
            <Link to="/" className="text-lg font-bold text-slate-900 dark:text-white">
              FinanceFlow
            </Link>
          </div>
          <h2 className="text-2xl font-bold text-slate-900 dark:text-white">{title}</h2>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{subtitle}</p>
          <div className="mt-8">{children}</div>
        </div>
      </div>
    </div>
  )
}