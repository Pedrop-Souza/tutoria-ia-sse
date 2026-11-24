import { useCallback, useState } from 'react'
import Login from './components/Login'
import Tutoria from './components/Tutoria'
import './App.css'

function App() {
  const [token, setToken] = useState<string | null>(null)
  const [username, setUsername] = useState('')

  function entrar(novoToken: string, nomeUsuario: string) {
    setToken(novoToken)
    setUsername(nomeUsuario)
  }

  const sair = useCallback(() => {
    setToken(null)
    setUsername('')
  }, [])

  if (!token) {
    return <Login onLogin={entrar} />
  }
  return <Tutoria token={token} username={username} onLogout={sair} />
}

export default App
