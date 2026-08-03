import { createContext, useContext, useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import { api, clearSession, TOKEN_KEY, REFRESH_KEY, USER_KEY } from '../lib/api'
import type { AuthResponse, UserProfile } from '../types'

interface AuthContextValue {
  user: UserProfile | null
  loading: boolean
  login: (email: string, senha: string) => Promise<void>
  register: (nome: string, email: string, senha: string) => Promise<void>
  logout: () => Promise<void>
  setUser: (user: UserProfile) => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem(TOKEN_KEY)
    if (!token) {
      setLoading(false)
      return
    }
    const cached = localStorage.getItem(USER_KEY)
    if (cached) {
      try {
        setUser(JSON.parse(cached))
      } catch {
        /* ignore */
      }
    }
    api
      .get<UserProfile>('/users/profile')
      .then(({ data }) => {
        setUser(data)
        localStorage.setItem(USER_KEY, JSON.stringify(data))
      })
      .catch(() => clearSession())
      .finally(() => setLoading(false))

    const onLogout = () => {
      clearSession()
      setUser(null)
    }
    window.addEventListener('auth:logout', onLogout)
    return () => window.removeEventListener('auth:logout', onLogout)
  }, [])

  const persist = (data: AuthResponse) => {
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(REFRESH_KEY, data.refreshToken)
    const profile: UserProfile = {
      id: data.id,
      nome: data.nome,
      email: data.email,
      avatarUrl: data.avatarUrl ?? null,
      createdAt: '',
    }
    setUser(profile)
    localStorage.setItem(USER_KEY, JSON.stringify(profile))
  }

  const login = async (email: string, senha: string) => {
    const { data } = await api.post<AuthResponse>('/auth/login', { email, senha })
    persist(data)
  }

  const register = async (nome: string, email: string, senha: string) => {
    const { data } = await api.post<AuthResponse>('/auth/register', { nome, email, senha })
    persist(data)
  }

  const logout = async () => {
    try {
      await api.post('/auth/logout')
    } catch {
      /* token já inválido */
    }
    clearSession()
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth deve ser usado dentro de AuthProvider')
  return ctx
}
