import { useCallback, useEffect, useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import {
  Plus,
  Search,
  Pencil,
  Trash2,
  FileDown,
  TrendingUp,
  TrendingDown,
  Receipt,
} from 'lucide-react'
import { api, getErrorMessage } from '../lib/api'
import type { Category, CategoryTipo, Page, Transaction, TransactionPayload } from '../types'
import { formatCurrency, formatDate, today } from '../lib/format'
import {
  Button,
  Card,
  Input,
  Select,
  Modal,
  ConfirmDialog,
  Pagination,
  EmptyState,
  Spinner,
  Badge,
} from '../components/ui'

interface TransactionForm {
  descricao: string
  valor: string
  data: string
  categoriaId: string
}

interface TransactionPageProps {
  tipo: Exclude<CategoryTipo, 'OUTRO'>
  title: string
  subtitle: string
  emptyTitle: string
}

export function TransactionPage({ tipo, title, subtitle, emptyTitle }: TransactionPageProps) {
  const isReceita = tipo === 'RECEITA'
  const endpoint = isReceita ? '/receitas' : '/despesas'
  const exportUrl = isReceita ? '/import-export/export/receitas' : '/import-export/export/despesas'

  const [rows, setRows] = useState<Page<Transaction> | null>(null)
  const [categories, setCategories] = useState<Category[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [search, setSearch] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [start, setStart] = useState('')
  const [end, setEnd] = useState('')
  const [valMin, setValMin] = useState('')
  const [valMax, setValMax] = useState('')
  const [page, setPage] = useState(0)
  const [sortBy, setSortBy] = useState('data')
  const [direction, setDirection] = useState('DESC')

  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Transaction | null>(null)
  const [deleting, setDeleting] = useState<Transaction | null>(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<TransactionForm>()

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const params: Record<string, string | number> = {
        page,
        size: 10,
        sortBy,
        direction,
      }
      if (search) params.search = search
      if (categoryId) params.categoryId = categoryId
      if (start) params.start = start
      if (end) params.end = end
      if (valMin) params.valMin = valMin
      if (valMax) params.valMax = valMax
      const { data } = await api.get<Page<Transaction>>(endpoint, { params })
      setRows(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }, [endpoint, page, sortBy, direction, search, categoryId, start, end, valMin, valMax])

  useEffect(() => {
    load()
  }, [load])

  useEffect(() => {
    api
      .get<Category[]>(`/categories/tipo/${tipo}`)
      .then(({ data }) => setCategories(data))
      .catch(() => setCategories([]))
  }, [tipo])

  const openCreate = () => {
    setEditing(null)
    reset({ descricao: '', valor: '', data: today(), categoriaId: '' })
    setModalOpen(true)
  }

  const openEdit = (row: Transaction) => {
    setEditing(row)
    reset({
      descricao: row.descricao,
      valor: String(row.valor),
      data: row.data,
      categoriaId: String(row.categoriaId),
    })
    setModalOpen(true)
  }

  const onSubmit = async (form: TransactionForm) => {
    setError(null)
    try {
      const payload: TransactionPayload = {
        descricao: form.descricao,
        valor: Number(form.valor.replace(',', '.')),
        data: form.data,
        categoriaId: Number(form.categoriaId),
      }
      if (editing) {
        await api.put(`${endpoint}/${editing.id}`, payload)
      } else {
        await api.post(endpoint, payload)
      }
      setModalOpen(false)
      load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const confirmDelete = async () => {
    if (!deleting) return
    setDeleteLoading(true)
    try {
      await api.delete(`${endpoint}/${deleting.id}`)
      setDeleting(null)
      load()
    } catch (err) {
      setError(getErrorMessage(err))
      setDeleting(null)
    } finally {
      setDeleteLoading(false)
    }
  }

  const exportExcel = async () => {
    try {
      const { data } = await api.get(exportUrl, { responseType: 'blob' })
      const url = URL.createObjectURL(data as Blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${isReceita ? 'receitas' : 'despesas'}.xlsx`
      a.click()
      URL.revokeObjectURL(url)
    } catch {
      setError('Não foi possível exportar o arquivo')
    }
  }

  const total = useMemo(
    () => rows?.content.reduce((sum, r) => sum + r.valor, 0) ?? 0,
    [rows],
  )

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">{title}</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">{subtitle}</p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" onClick={exportExcel}>
            <FileDown className="h-4 w-4" />
            Exportar Excel
          </Button>
          <Button size="sm" onClick={openCreate}>
            <Plus className="h-4 w-4" />
            Nova {isReceita ? 'receita' : 'despesa'}
          </Button>
        </div>
      </div>

      <Card className="p-4">
        <div className="grid grid-cols-2 gap-3 md:grid-cols-3 xl:grid-cols-6">
          <div className="col-span-2 md:col-span-1">
            <Input
              placeholder="Buscar descrição..."
              value={search}
              onChange={(e) => {
                setSearch(e.target.value)
                setPage(0)
              }}
              icon={<Search className="h-4 w-4" />}
            />
          </div>
          <Select
            value={categoryId}
            onChange={(e) => {
              setCategoryId(e.target.value)
              setPage(0)
            }}
          >
            <option value="">Todas as categorias</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nome}
              </option>
            ))}
          </Select>
          <Input type="date" value={start} onChange={(e) => { setStart(e.target.value); setPage(0) }} />
          <Input type="date" value={end} onChange={(e) => { setEnd(e.target.value); setPage(0) }} />
          <Input
            type="number"
            step="0.01"
            min="0"
            placeholder="Valor mín."
            value={valMin}
            onChange={(e) => { setValMin(e.target.value); setPage(0) }}
          />
          <Input
            type="number"
            step="0.01"
            min="0"
            placeholder="Valor máx."
            value={valMax}
            onChange={(e) => { setValMax(e.target.value); setPage(0) }}
          />
        </div>
      </Card>

      <Card className="overflow-hidden">
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-3 dark:border-slate-800">
          <p className="text-sm text-slate-500 dark:text-slate-400">
            {rows ? `${rows.totalElements} registro(s)` : ''}
          </p>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Total:{' '}
            <span
              className={
                isReceita
                  ? 'font-semibold text-emerald-600 dark:text-emerald-400'
                  : 'font-semibold text-red-500 dark:text-red-400'
              }
            >
              {formatCurrency(total)}
            </span>
          </p>
        </div>

        {error && <p className="px-5 py-4 text-sm text-red-500">{error}</p>}

        {loading && !rows ? (
          <div className="flex justify-center py-20">
            <Spinner />
          </div>
        ) : rows && rows.content.length === 0 ? (
          <EmptyState
            icon={<Receipt className="h-6 w-6" />}
            title={emptyTitle}
            subtitle="Ajuste os filtros ou cadastre um novo registro"
          />
        ) : (
          rows && (
            <>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500 dark:bg-slate-900/60 dark:text-slate-400">
                    <tr>
                      <th className="px-5 py-3 font-medium">
                        <button
                          className="flex items-center gap-1 hover:text-slate-800 dark:hover:text-slate-200"
                          onClick={() => {
                            if (sortBy === 'descricao') {
                              setDirection((d) => (d === 'ASC' ? 'DESC' : 'ASC'))
                            } else {
                              setSortBy('descricao')
                              setDirection('ASC')
                            }
                          }}
                        >
                          Descrição
                        </button>
                      </th>
                      <th className="px-5 py-3 font-medium">Categoria</th>
                      <th className="px-5 py-3 font-medium">
                        <button
                          className="flex items-center gap-1 hover:text-slate-800 dark:hover:text-slate-200"
                          onClick={() => {
                            if (sortBy === 'data') {
                              setDirection((d) => (d === 'ASC' ? 'DESC' : 'ASC'))
                            } else {
                              setSortBy('data')
                              setDirection('DESC')
                            }
                          }}
                        >
                          Data {sortBy === 'data' ? (direction === 'ASC' ? '↑' : '↓') : ''}
                        </button>
                      </th>
                      <th className="px-5 py-3 text-right font-medium">
                        <button
                          className="ml-auto flex items-center gap-1 hover:text-slate-800 dark:hover:text-slate-200"
                          onClick={() => {
                            if (sortBy === 'valor') {
                              setDirection((d) => (d === 'ASC' ? 'DESC' : 'ASC'))
                            } else {
                              setSortBy('valor')
                              setDirection('DESC')
                            }
                          }}
                        >
                          Valor {sortBy === 'valor' ? (direction === 'ASC' ? '↑' : '↓') : ''}
                        </button>
                      </th>
                      <th className="px-5 py-3 text-right font-medium">Ações</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {rows.content.map((row) => (
                      <tr key={row.id} className="transition-colors hover:bg-slate-50 dark:hover:bg-slate-900/50">
                        <td className="px-5 py-3.5">
                          <div className="flex items-center gap-3">
                            <div
                              className={
                                isReceita
                                  ? 'flex h-8 w-8 items-center justify-center rounded-xl bg-emerald-100 text-emerald-600 dark:bg-emerald-500/15 dark:text-emerald-400'
                                  : 'flex h-8 w-8 items-center justify-center rounded-xl bg-red-100 text-red-500 dark:bg-red-500/15 dark:text-red-400'
                              }
                            >
                              {isReceita ? <TrendingUp className="h-4 w-4" /> : <TrendingDown className="h-4 w-4" />}
                            </div>
                            <span className="font-medium text-slate-800 dark:text-slate-100">{row.descricao}</span>
                          </div>
                        </td>
                        <td className="px-5 py-3.5">
                          <Badge color={isReceita ? 'brand' : 'slate'}>{row.categoriaNome}</Badge>
                        </td>
                        <td className="px-5 py-3.5 text-slate-500 dark:text-slate-400">{formatDate(row.data)}</td>
                        <td
                          className={`px-5 py-3.5 text-right font-semibold ${
                            isReceita
                              ? 'text-emerald-600 dark:text-emerald-400'
                              : 'text-red-500 dark:text-red-400'
                          }`}
                        >
                          {formatCurrency(row.valor)}
                        </td>
                        <td className="px-5 py-3.5">
                          <div className="flex justify-end gap-1">
                            <button
                              onClick={() => openEdit(row)}
                              className="rounded-lg p-2 text-slate-400 transition-colors hover:bg-brand-50 hover:text-brand-600 dark:hover:bg-brand-500/10 dark:hover:text-brand-400"
                              title="Editar"
                            >
                              <Pencil className="h-4 w-4" />
                            </button>
                            <button
                              onClick={() => setDeleting(row)}
                              className="rounded-lg p-2 text-slate-400 transition-colors hover:bg-red-50 hover:text-red-500 dark:hover:bg-red-500/10 dark:hover:text-red-400"
                              title="Excluir"
                            >
                              <Trash2 className="h-4 w-4" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="border-t border-slate-200 px-4 dark:border-slate-800">
                <Pagination
                  page={rows.number}
                  totalPages={rows.totalPages}
                  totalElements={rows.totalElements}
                  onChange={setPage}
                />
              </div>
            </>
          )
        )}
      </Card>

      <Modal
        open={modalOpen}
        title={editing ? `Editar ${isReceita ? 'receita' : 'despesa'}` : `Nova ${isReceita ? 'receita' : 'despesa'}`}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <Button variant="secondary" onClick={() => setModalOpen(false)}>
              Cancelar
            </Button>
            <Button type="submit" form="transaction-form" loading={isSubmitting}>
              Salvar
            </Button>
          </>
        }
      >
        <form id="transaction-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
          {error && <p className="text-sm text-red-500">{error}</p>}
          <Input
            label="Descrição"
            placeholder="Ex.: Salário, Mercado, Aluguel..."
            error={errors.descricao?.message}
            {...register('descricao', {
              required: 'Informe a descrição',
              maxLength: { value: 255, message: 'Máximo de 255 caracteres' },
            })}
          />
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Valor (R$)"
              type="number"
              step="0.01"
              min="0.01"
              placeholder="0,00"
              error={errors.valor?.message}
              {...register('valor', {
                required: 'Informe o valor',
                validate: (v) => Number(v) > 0 || 'O valor deve ser maior que zero',
              })}
            />
            <Input
              label="Data"
              type="date"
              error={errors.data?.message}
              {...register('data', { required: 'Informe a data' })}
            />
          </div>
          <Select
            label="Categoria"
            error={errors.categoriaId?.message}
            {...register('categoriaId', { required: 'Selecione uma categoria' })}
          >
            <option value="">Selecione...</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nome}
              </option>
            ))}
          </Select>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleting}
        title={`Excluir ${isReceita ? 'receita' : 'despesa'}`}
        message={`Tem certeza que deseja excluir "${deleting?.descricao}"? Esta ação não pode ser desfeita.`}
        onCancel={() => setDeleting(null)}
        onConfirm={confirmDelete}
        loading={deleteLoading}
      />
    </div>
  )
}