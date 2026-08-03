import { TransactionPage } from './TransactionPage'

export function ReceitasPage() {
  return (
    <TransactionPage
      tipo="RECEITA"
      title="Receitas"
      subtitle="Todas as suas entradas de dinheiro"
      emptyTitle="Nenhuma receita encontrada"
    />
  )
}
