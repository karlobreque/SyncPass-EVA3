import { Redirect, Route, Router, Switch } from 'wouter'
import { ThemeToggle } from './components/atoms/ThemeToggle'
import { useTheme } from './hooks/useTheme'
import { Dashboard } from './pages/Dashboard'
import { Home } from './pages/Home'
import { RequireAuth } from './routing/RequireAuth'
import { RequireRole } from './routing/RequireRole'

function AppRoutes() {
  return (
    <Switch>
      <Route path="/" component={Home} />
      <Route path="/dashboard">
        <RequireAuth>
          <Dashboard />
        </RequireAuth>
      </Route>
      <Route path="/admin">
        <RequireRole role="Administrador">
          <Dashboard />
        </RequireRole>
      </Route>
      <Route path="/docente">
        <RequireRole role="Docente">
          <Dashboard />
        </RequireRole>
      </Route>
      <Route path="/voluntario">
        <RequireRole role="Voluntario">
          <Dashboard />
        </RequireRole>
      </Route>
      <Route path="/beneficiario">
        <RequireRole role="Beneficiario">
          <Dashboard />
        </RequireRole>
      </Route>
      <Route>
        <Redirect to="/" />
      </Route>
    </Switch>
  )
}

function App() {
  const { theme, toggle } = useTheme()

  return (
    <Router>
      <AppRoutes />
      <ThemeToggle theme={theme} onToggle={toggle} />
    </Router>
  )
}

export default App
