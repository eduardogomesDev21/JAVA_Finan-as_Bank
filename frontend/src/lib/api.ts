import axios, { AxiosError } from 'axios'
import type { InternalAxiosRequestConfig } from 'axios'

export const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

export const TOKEN_KEY = 'ff_token'
export const REFRESH_KEY = 'ff_refresh'
export const USER_KEY = 'ff_user'

export const api = axios.create({ baseURL: API_URL })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let refreshPromise: Promise<string | null> | null = null

async function tryRefresh(): Promise<string | null> {
  const refreshToken = localStorage.getItem(REFRESH_KEY)
  if (!refreshToken) return null
  try {
    const { data } = await axios.post(`${API_URL}/auth/refresh`, { refreshToken })
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(REFRESH_KEY, data.refreshToken)
    return data.token
  } catch {
    clearSession()
    return null
  }
}

type RetryConfig = InternalAxiosRequestConfig & { _retry?: boolean }

api.interceptors.response.use(
  (res) => res,
  async (error: AxiosError) => {
    const original = error.config as RetryConfig | undefined
    if (error.response?.status === 401 && original && !original._retry) {
      original._retry = true
      refreshPromise ??= tryRefresh()
      const token = await refreshPromise
      refreshPromise = null
      if (token) {
        original.headers.Authorization = `Bearer ${token}`
        return api(original)
      }
      window.dispatchEvent(new Event('auth:logout'))
    }
    return Promise.reject(error)
  },
)

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(REFRESH_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { message?: string; details?: string[] } | undefined
    if (data?.details?.length) return data.details[0]
    if (data?.message) return data.message
    if (error.response?.status === 403) return 'Acesso negado'
    if (error.response?.status === 401) return 'Sessão expirada, faça login novamente'
    if (!error.response) return 'Não foi possível conectar ao servidor'
    return `Erro ${error.response.status}`
  }
  return 'Ocorreu um erro inesperado'
}