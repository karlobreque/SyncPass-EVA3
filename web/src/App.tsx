import { Home } from './pages/Home'
import { ThemeToggle } from './components/ThemeToggle'
import { useTheme } from './hooks/useTheme'

function App() {
  const { theme, toggle } = useTheme()

  return (
    <>
      <Home />
      <ThemeToggle theme={theme} onToggle={toggle} />
    </>
  )
}

export default App
