import { lazy, Suspense } from 'react'
import { BrowserRouter, Routes, Route, Navigate, Outlet } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import { ThemeProvider } from './context/ThemeContext'
import { ProtectedRoute } from './components/ProtectedRoute'
import { Layout } from './components/Layout'
import { Spinner } from './components/ui'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'

const DashboardPage = lazy(() => import('./pages/DashboardPage').then((m) => ({ default: m.DashboardPage })))
const ReceitasPage = lazy(() => import('./pages/ReceitasPage').then((m) => ({ default: m.ReceitasPage })))
const DespesasPage = lazy(() => import('./pages/DespesasPage').then((m) => ({ default: m.DespesasPage })))
const CategoriasPage = lazy(() => import('./pages/CategoriasPage').then((m) => ({ default: m.CategoriasPage })))
const PerfilPage = lazy(() => import('./pages/PerfilPage').then((m) => ({ default: m.PerfilPage })))

function PageLoader() {
  return (
    <div className="flex justify-center py-24">
      <Spinner />
    </div>
  )
}

function AppContent() {
  const { user } = useAuth()

  return (
    <Routes>
      <Route
        path="/login"
        element={
          user ? <Navigate to="/dashboard" replace /> : <LoginPage />
        }
      />
      <Route
        path="/cadastro"
        element={
          user ? <Navigate to="/dashboard" replace /> : <RegisterPage />
        }
      />
      <Route
        element={
          <ProtectedRoute>
            <Layout>
              <Suspense fallback={<PageLoader />}>
                <Outlet />
              </Suspense>
            </Layout>
          </ProtectedRoute>
        }
      >
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/receitas" element={<ReceitasPage />} />
        <Route path="/despesas" element={<DespesasPage />} />
        <Route path="/categorias" element={<CategoriasPage />} />
        <Route path="/perfil" element={<PerfilPage />} />
      </Route>
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}

export function App() {
  return (
    <BrowserRouter>
      <ThemeProvider>
        <AuthProvider>
          <AppContent />
        </AuthProvider>
      </ThemeProvider>
    </BrowserRouter>
  )
}

export default App