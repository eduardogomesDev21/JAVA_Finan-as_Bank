export type CategoryTipo = 'RECEITA' | 'DESPESA'

export interface AuthResponse {
  token: string
  refreshToken: string
  id: number
  nome: string
  email: string
  avatarUrl?: string | null
}

export interface LoginRequest {
  email: string
  senha: string
}

export interface RegisterRequest {
  nome: string
  email: string
  senha: string
}

export interface Category {
  id: number
  nome: string
  tipo: CategoryTipo
  userId?: number | null
}

export interface Transaction {
  id: number
  descricao: string
  valor: number
  data: string
  categoriaId: number
  categoriaNome: string
  usuarioId: number
}

export interface TransactionPayload {
  descricao: string
  valor: number
  data: string
  categoriaId: number
}

export interface Page<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
}

export interface TransactionRow {
  id: number
  descricao: string
  valor: number
  data: string
  categoriaNome: string
  tipo: CategoryTipo
}

export interface ChartData {
  name: string
  value: number
}

export interface MonthlyComparison {
  mes: string
  receitas: number
  despesas: number
}

export interface DailyEvolution {
  data: string
  saldoAcumulado: number
}

export interface DashboardResponse {
  saldoAtual: number
  totalReceitas: number
  totalDespesas: number
  economiaMes: number
  mediaGastosMensais: number
  categoriaMaiorGasto: string
  valorMaiorGasto: number
  categoriaMaiorReceita: string
  valorMaiorReceita: number
  quantidadeTransacoes: number
  ultimasMovimentacoes: TransactionRow[]
  gastosPorCategoria: ChartData[]
  receitasPorCategoria: ChartData[]
  comparativoMensal: MonthlyComparison[]
  evolucaoSaldo: DailyEvolution[]
}

export interface UserProfile {
  id: number
  nome: string
  email: string
  avatarUrl?: string | null
  createdAt: string
}

export interface ImportPreviewRow {
  descricao: string
  valor: number
  data: string
  categoriaNome: string
  tipo: CategoryTipo
  valida: boolean
  erroMensagem?: string | null
}

export interface ImportReport {
  totalLinhas: number
  sucessos: number
  falhas: number
}
