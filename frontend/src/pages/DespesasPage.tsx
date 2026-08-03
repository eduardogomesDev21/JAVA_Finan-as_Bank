import { TransactionPage } from './TransactionPage'

export function DespesasPage() {
  return (
    <TransactionPage
      tipo="DESPESA"
      title="Despesas"
      subtitle="Todas as suas saídas de dinheiro"
      emptyTitle="Nenhuma despesa encontrada"
    />
  )
}
