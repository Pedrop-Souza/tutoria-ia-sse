import { useState, type FormEvent } from 'react'
import { login } from '../api'

interface Props {
  onLogin: (token: string, username: string) => void
}

function Login({ onLogin }: Props) {
  const [username, setUsername] = useState('aluno1')
  const [password, setPassword] = useState('')
  const [erro, setErro] = useState('')

  async function entrar(event: FormEvent) {
    event.preventDefault()
    try {
      const token = await login(username, password)
      onLogin(token, username)
    } catch (e) {
      setErro((e as Error).message)
    }
  }

  return (
    <form className="login" onSubmit={entrar}>
      <h1>Tutoria com IA</h1>
      <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="Usuário" />
      <input
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        placeholder="Senha"
      />
      <button type="submit">Entrar</button>
      {erro && <p className="erro">{erro}</p>}
    </form>
  )
}

export default Login
