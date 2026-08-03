import { useCallback, useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { Plus, Pencil, Trash2, Tags, ShieldCheck } from 'lucide-react'
import { api, getErrorMessage } from '../lib/api'
import type { Category, CategoryTipo } from '../types'
import {
  Button,
  Card,
  Input,
  Select,
  Modal,
  ConfirmDialog,
  EmptyState,
  Spinner,
  Badge,
  cn,
} from '../components/ui'

interface CategoryForm {
  nome: string
  tipo: CategoryTipo
}

export function CategoriasPage() {
  const [categories, setCategories] = useState<Category[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [tab, setTab] = useState<CategoryTipo>('RECEITA')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Category | null>(null)
  const [deleting, setDeleting] = useState<Category | null>(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<CategoryForm>({ defaultValues: { tipo: 'DESPESA' } })

  const load = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const { data } = await api.get<Category[]>('/categories')
      setCategories(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const visible = categories.filter((c) => c.tipo === tab)

  const openCreate = () => {
    setEditing(null)
    reset({ nome: '', tipo: tab })
    setModalOpen(true)
  }

  const openEdit = (cat: Category) => {
    setEditing(cat)
    reset({ nome: cat.nome, tipo: cat.tipo })
    setModalOpen(true)
  }

  const onSubmit = async (form: CategoryForm) => {
    setError(null)
    try {
      const payload = { nome: form.nome.trim(), tipo: form.tipo }
      if (editing) {
        await api.put(`/categories/${editing.id}`, payload)
      } else {
        await api.post('/categories', payload)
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
      await api.delete(`/categories/${deleting.id}`)
      setDeleting(null)
      load()
    } catch (err) {
      setError(getErrorMessage(err))
      setDeleting(null)
    } finally {
      setDeleteLoading(false)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-1.5">
          {(['RECEITA', 'DESPESA'] as CategoryTipo[]).map((t) => (
            <button
              key={t}
              onClick={() => setTab(t)}
              className={cn(
                'rounded-xl px-4 py-2 text-sm font-medium transition-colors',
                tab === t
                  ? 'bg-brand-600 text-white shadow-sm shadow-brand-600/30'
                  : 'bg-white text-slate-600 hover:bg-slate-100 dark:bg-slate-900 dark:text-slate-300 dark:hover:bg-slate-800',
              )}
            >
              {t === 'RECEITA' ? 'Receitas' : 'Despesas'}
            </button>
          ))}
        </div>
        <Button size="sm" onClick={openCreate}>
          <Plus className="h-4 w-4" />
          Nova categoria
        </Button>
      </div>

      {error && <Card className="p-4 text-sm text-red-500">{error}</Card>}

      {loading ? (
        <div className="flex justify-center py-20">
          <Spinner />
        </div>
      ) : visible.length === 0 ? (
        <Card>
          <EmptyState
            icon={<Tags className="h-6 w-6" />}
            title="Nenhuma categoria"
            subtitle="Crie uma categoria personalizada para este tipo"
          />
        </Card>
      ) : (
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {visible.map((cat) => {
            const isDefault = !cat.userId
            return (
              <Card key={cat.id} className="flex items-center justify-between gap-3 p-4">
                <div className="flex items-center gap-3">
                  <div
                    className={cn(
                      'flex h-10 w-10 items-center justify-center rounded-xl',
                      cat.tipo === 'RECEITA'
                        ? 'bg-emerald-100 text-emerald-600 dark:bg-emerald-500/15 dark:text-emerald-400'
                        : 'bg-red-100 text-red-500 dark:bg-red-500/15 dark:text-red-400',
                    )}
                  >
                    <Tags className="h-5 w-5" />
                  </div>
                  <div>
                    <p className="font-medium text-slate-900 dark:text-white">{cat.nome}</p>
                    <div className="mt-0.5">
                      {isDefault ? (
                        <Badge color="slate">
                          <ShieldCheck className="mr-1 h-3 w-3" /> Padrão
                        </Badge>
                      ) : (
                        <Badge color="brand">Personalizada</Badge>
                      )}
                    </div>
                  </div>
                </div>
                {!isDefault && (
                  <div className="flex gap-1">
                    <button
                      onClick={() => openEdit(cat)}
                      className="rounded-lg p-2 text-slate-400 transition-colors hover:bg-brand-50 hover:text-brand-600 dark:hover:bg-brand-500/10 dark:hover:text-brand-400"
                      title="Editar"
                    >
                      <Pencil className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => setDeleting(cat)}
                      className="rounded-lg p-2 text-slate-400 transition-colors hover:bg-red-50 hover:text-red-500 dark:hover:bg-red-500/10 dark:hover:text-red-400"
                      title="Excluir"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                )}
              </Card>
            )
          })}
        </div>
      )}

      <Modal
        open={modalOpen}
        title={editing ? 'Editar categoria' : 'Nova categoria'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <Button variant="secondary" onClick={() => setModalOpen(false)}>
              Cancelar
            </Button>
            <Button type="submit" form="category-form" loading={isSubmitting}>
              Salvar
            </Button>
          </>
        }
      >
        <form id="category-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
          {error && <p className="text-sm text-red-500">{error}</p>}
          <Input
            label="Nome"
            placeholder="Ex.: Viagens, Investimentos..."
            error={errors.nome?.message}
            {...register('nome', { required: 'Informe o nome da categoria' })}
          />
          <Select label="Tipo" error={errors.tipo?.message} {...register('tipo')}>
            <option value="RECEITA">Receita</option>
            <option value="DESPESA">Despesa</option>
          </Select>
        </form>
      </Modal>

      <ConfirmDialog
        open={!!deleting}
        title="Excluir categoria"
        message={`Tem certeza que deseja excluir a categoria "${deleting?.nome}"? Categorias em uso não podem ser excluídas.`}
        onCancel={() => setDeleting(null)}
        onConfirm={confirmDelete}
        loading={deleteLoading}
      />
    </div>
  )
}