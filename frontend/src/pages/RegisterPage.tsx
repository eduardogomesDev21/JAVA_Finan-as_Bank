import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { Mail, Lock, User, AlertCircle } from 'lucide-react'
import { AuthLayout } from '../components/AuthLayout'
import { Input, Button } from '../components/ui'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../lib/api'

interface RegisterForm {
  nome: string
  email: string
  senha: string
  confirmarSenha: string
}

export function RegisterPage() {
  const { register: registerUser } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>()

  const onSubmit = async (data: RegisterForm) => {
    setError(null)
    try {
      await registerUser(data.nome, data.email, data.senha)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  return (
    <AuthLayout
      title="Crie sua conta"
      subtitle="Comece a controlar suas finanças em menos de um minuto"
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        {error && (
          <div className="flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-600 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400">
            <AlertCircle className="h-4 w-4 shrink-0" />
            {error}
          </div>
        )}
        <Input
          label="Nome"
          placeholder="Seu nome"
          icon={<User className="h-4 w-4" />}
          autoComplete="name"
          error={errors.nome?.message}
          {...register('nome', {
            required: 'Informe seu nome',
            minLength: { value: 2, message: 'Nome muito curto' },
          })}
        />
        <Input
          label="E-mail"
          type="email"
          placeholder="voce@exemplo.com"
          icon={<Mail className="h-4 w-4" />}
          autoComplete="email"
          error={errors.email?.message}
          {...register('email', {
            required: 'Informe seu e-mail',
            pattern: { value: /^\S+@\S+\.\S+$/, message: 'E-mail inválido' },
          })}
        />
        <Input
          label="Senha"
          type="password"
          placeholder="Mínimo 6 caracteres"
          icon={<Lock className="h-4 w-4" />}
          autoComplete="new-password"
          error={errors.senha?.message}
          {...register('senha', {
            required: 'Informe uma senha',
            minLength: { value: 6, message: 'A senha deve ter no mínimo 6 caracteres' },
          })}
        />
        <Input
          label="Confirmar senha"
          type="password"
          placeholder="Repita a senha"
          icon={<Lock className="h-4 w-4" />}
          autoComplete="new-password"
          error={errors.confirmarSenha?.message}
          {...register('confirmarSenha', {
            required: 'Confirme sua senha',
            validate: (value) => value === watch('senha') || 'As senhas não conferem',
          })}
        />
        <Button type="submit" loading={isSubmitting} className="mt-2 w-full">
          Criar conta
        </Button>
        <p className="text-center text-sm text-slate-500 dark:text-slate-400">
          Já tem uma conta?{' '}
          <Link to="/login" className="font-medium text-brand-600 hover:underline dark:text-brand-400">
            Entrar
          </Link>
        </p>
      </form>
    </AuthLayout>
  )
}