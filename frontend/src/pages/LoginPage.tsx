import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { Mail, Lock, AlertCircle } from 'lucide-react'
import { AuthLayout } from '../components/AuthLayout'
import { Input, Button } from '../components/ui'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../lib/api'

interface LoginForm {
  email: string
  senha: string
}

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>()

  const onSubmit = async (data: LoginForm) => {
    setError(null)
    try {
      await login(data.email, data.senha)
      const from = (location.state as { from?: string } | null)?.from ?? '/dashboard'
      navigate(from, { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  return (
    <AuthLayout title="Bem-vindo de volta" subtitle="Entre na sua conta para acessar suas finanças">
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        {error && (
          <div className="flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-600 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400">
            <AlertCircle className="h-4 w-4 shrink-0" />
            {error}
          </div>
        )}
        <Input
          label="E-mail"
          type="email"
          placeholder="voce@exemplo.com"
          icon={<Mail className="h-4 w-4" />}
          autoComplete="email"
          error={errors.email?.message}
          {...register('email', { required: 'Informe seu e-mail' })}
        />
        <Input
          label="Senha"
          type="password"
          placeholder="••••••••"
          icon={<Lock className="h-4 w-4" />}
          autoComplete="current-password"
          error={errors.senha?.message}
          {...register('senha', { required: 'Informe sua senha' })}
        />
        <Button type="submit" loading={isSubmitting} className="mt-2 w-full">
          Entrar
        </Button>
        <p className="text-center text-sm text-slate-500 dark:text-slate-400">
          Ainda não tem conta?{' '}
          <Link to="/cadastro" className="font-medium text-brand-600 hover:underline dark:text-brand-400">
            Cadastre-se
          </Link>
        </p>
      </form>
    </AuthLayout>
  )
}