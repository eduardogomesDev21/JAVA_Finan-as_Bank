import { useEffect, useRef, useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { Camera, Save, KeyRound, CheckCircle2, UserRound, Lock } from 'lucide-react'
import { api, getErrorMessage } from '../lib/api'
import type { UserProfile } from '../types'
import { useAuth } from '../context/AuthContext'
import { Button, Card, Input, ConfirmDialog, Spinner } from '../components/ui'

interface ProfileForm {
  nome: string
  email: string
}

interface PasswordForm {
  senhaAntiga: string
  novaSenha: string
  confirmarSenha: string
}

export function PerfilPage() {
  const { user, logout, setUser } = useAuth()
  const navigate = useNavigate()
  const fileRef = useRef<HTMLInputElement>(null)
  const [avatarLoading, setAvatarLoading] = useState(false)
  const [profileSuccess, setProfileSuccess] = useState(false)
  const [passwordSuccess, setPasswordSuccess] = useState(false)
  const [deleteOpen, setDeleteOpen] = useState(false)
  const [deleteLoading, setDeleteLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const profileForm = useForm<ProfileForm>()
  const passwordForm = useForm<PasswordForm>()

  useEffect(() => {
    if (user) {
      profileForm.reset({ nome: user.nome, email: user.email })
    }
  }, [user, profileForm])

  const handleAvatar = async (file: File) => {
    setAvatarLoading(true)
    setError(null)
    try {
      const base64 = await new Promise<string>((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = () => resolve(String(reader.result))
        reader.onerror = reject
        reader.readAsDataURL(file)
      })
      const { data } = await api.put<UserProfile>('/users/avatar', { avatarUrl: base64 })
      setUser(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setAvatarLoading(false)
    }
  }

  const onSubmitProfile = async (form: ProfileForm) => {
    setError(null)
    setProfileSuccess(false)
    try {
      const { data } = await api.put<UserProfile>('/users/profile', {
        nome: form.nome,
        email: form.email,
      })
      setUser(data)
      setProfileSuccess(true)
      setTimeout(() => setProfileSuccess(false), 3000)
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const onSubmitPassword = async (form: PasswordForm) => {
    setError(null)
    setPasswordSuccess(false)
    try {
      await api.put('/users/password', {
        senhaAntiga: form.senhaAntiga,
        novaSenha: form.novaSenha,
      })
      passwordForm.reset()
      setPasswordSuccess(true)
      setTimeout(() => setPasswordSuccess(false), 3000)
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const confirmDelete = async () => {
    setDeleteLoading(true)
    try {
      await api.delete('/users/account')
      await logout()
      navigate('/login', { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
      setDeleteOpen(false)
      setDeleteLoading(false)
    }
  }

  if (!user) return null

  const initials = user.nome
    .split(' ')
    .slice(0, 2)
    .map((p) => p[0])
    .join('')
    .toUpperCase()

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      {error && (
        <Card className="p-4 text-sm text-red-500">{error}</Card>
      )}

      <Card className="p-6">
        <div className="flex flex-col items-center gap-4 sm:flex-row sm:items-start">
          <div className="relative">
            <div className="flex h-24 w-24 items-center justify-center overflow-hidden rounded-full bg-gradient-to-br from-brand-500 to-brand-700 text-2xl font-bold text-white shadow-lg shadow-brand-600/30 ring-4 ring-white dark:ring-slate-800">
              {user.avatarUrl ? (
                <img src={user.avatarUrl} alt={user.nome} className="h-full w-full object-cover" />
              ) : (
                initials
              )}
            </div>
            <button
              onClick={() => fileRef.current?.click()}
              disabled={avatarLoading}
              className="absolute -bottom-1 -right-1 flex h-9 w-9 items-center justify-center rounded-full bg-brand-600 text-white shadow-md transition-colors hover:bg-brand-700 disabled:opacity-60"
              title="Alterar foto"
            >
              {avatarLoading ? <Spinner className="h-4 w-4 text-white" /> : <Camera className="h-4 w-4" />}
            </button>
            <input
              ref={fileRef}
              type="file"
              accept="image/*"
              className="hidden"
              onChange={(e) => {
                const file = e.target.files?.[0]
                if (file) handleAvatar(file)
              }}
            />
          </div>
          <div className="flex-1 space-y-1 pt-2">
            <h2 className="text-xl font-bold text-slate-900 dark:text-white">{user.nome}</h2>
            <p className="text-sm text-slate-500 dark:text-slate-400">{user.email}</p>
            <p className="text-xs text-slate-400 dark:text-slate-500">
              Conta criada em {new Date(user.createdAt || Date.now()).toLocaleDateString('pt-BR')}
            </p>
            <p className="pt-2 text-xs text-slate-400 dark:text-slate-500">
              Formato suportado: JPG, PNG ou GIF. A imagem é convertida para Base64.
            </p>
          </div>
        </div>
      </Card>

      <Card className="p-6">
        <h3 className="mb-4 flex items-center gap-2 font-semibold text-slate-900 dark:text-white">
          <UserRound className="h-5 w-5 text-brand-600" /> Dados do perfil
        </h3>
        {profileSuccess && (
          <p className="mb-3 flex items-center gap-2 rounded-xl bg-emerald-50 px-4 py-2 text-sm text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-400">
            <CheckCircle2 className="h-4 w-4" /> Perfil atualizado com sucesso
          </p>
        )}
        <form onSubmit={profileForm.handleSubmit(onSubmitProfile)} className="space-y-4" noValidate>
          <Input
            label="Nome"
            placeholder="Seu nome"
            error={profileForm.formState.errors.nome?.message}
            {...profileForm.register('nome', {
              required: 'Informe seu nome',
              minLength: { value: 2, message: 'Nome muito curto' },
            })}
          />
          <Input
            label="E-mail"
            type="email"
            placeholder="voce@exemplo.com"
            error={profileForm.formState.errors.email?.message}
            {...profileForm.register('email', {
              required: 'Informe seu e-mail',
              pattern: { value: /^\S+@\S+\.\S+$/, message: 'E-mail inválido' },
            })}
          />
          <Button type="submit" loading={profileForm.formState.isSubmitting}>
            <Save className="h-4 w-4" />
            Salvar alterações
          </Button>
        </form>
      </Card>

      <Card className="p-6">
        <h3 className="mb-4 flex items-center gap-2 font-semibold text-slate-900 dark:text-white">
          <KeyRound className="h-5 w-5 text-brand-600" /> Alterar senha
        </h3>
        {passwordSuccess && (
          <p className="mb-3 flex items-center gap-2 rounded-xl bg-emerald-50 px-4 py-2 text-sm text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-400">
            <CheckCircle2 className="h-4 w-4" /> Senha alterada com sucesso
          </p>
        )}
        <form onSubmit={passwordForm.handleSubmit(onSubmitPassword)} className="space-y-4" noValidate>
          <Input
            label="Senha atual"
            type="password"
            placeholder="••••••••"
            icon={<Lock className="h-4 w-4" />}
            error={passwordForm.formState.errors.senhaAntiga?.message}
            {...passwordForm.register('senhaAntiga', { required: 'Informe a senha atual' })}
          />
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input
              label="Nova senha"
              type="password"
              placeholder="Mínimo 6 caracteres"
              error={passwordForm.formState.errors.novaSenha?.message}
              {...passwordForm.register('novaSenha', {
                required: 'Informe a nova senha',
                minLength: { value: 6, message: 'A nova senha deve ter no mínimo 6 caracteres' },
              })}
            />
            <Input
              label="Confirmar nova senha"
              type="password"
              placeholder="Repita a nova senha"
              error={passwordForm.formState.errors.confirmarSenha?.message}
              {...passwordForm.register('confirmarSenha', {
                required: 'Confirme a nova senha',
                validate: (value) => value === passwordForm.watch('novaSenha') || 'As senhas não conferem',
              })}
            />
          </div>
          <Button type="submit" loading={passwordForm.formState.isSubmitting}>
            Alterar senha
          </Button>
        </form>
      </Card>

      <Card className="border-red-200 p-6 dark:border-red-500/30">
        <h3 className="mb-2 font-semibold text-red-600 dark:text-red-400">Zona de perigo</h3>
        <p className="mb-4 text-sm text-slate-500 dark:text-slate-400">
          Ao excluir sua conta, todas as suas receitas, despesas e categorias personalizadas serão removidas
          permanentemente.
        </p>
        <Button variant="danger" onClick={() => setDeleteOpen(true)}>
          Excluir minha conta
        </Button>
      </Card>

      <ConfirmDialog
        open={deleteOpen}
        title="Excluir conta"
        message="Esta ação é irreversível. Todos os seus dados serão permanentemente removidos. Deseja continuar?"
        onCancel={() => setDeleteOpen(false)}
        onConfirm={confirmDelete}
        loading={deleteLoading}
      />
    </div>
  )
}