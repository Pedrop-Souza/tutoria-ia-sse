import { useEffect, useState, type FormEvent } from 'react'
import { fetchEventSource } from '@microsoft/fetch-event-source'
import { API_URL, enviarPergunta, type Pergunta, type RespostaMensagem } from '../api'

interface Props {
  token: string
  username: string
  onLogout: () => void
}

// Erro que interrompe as tentativas de reconexão (ex: token inválido)
class ErroFatal extends Error {}

function Tutoria({ token, username, onLogout }: Props) {
  const [perguntas, setPerguntas] = useState<Pergunta[]>([])
  const [texto, setTexto] = useState('')
  const [conectado, setConectado] = useState(false)

  // Abre o stream SSE enviando o JWT no header (o EventSource nativo não permite headers)
  useEffect(() => {
    const controller = new AbortController()

    fetchEventSource(`${API_URL}/respostas/stream`, {
      headers: { Authorization: `Bearer ${token}` },
      signal: controller.signal,
      openWhenHidden: true,
      async onopen(response) {
        if (response.status === 401) {
          throw new ErroFatal('Token inválido ou expirado')
        }
        if (!response.ok) {
          throw new Error('Erro ao conectar') // cai no onerror e tenta de novo
        }
        setConectado(true)
      },
      onmessage(event) {
        if (event.event === 'resposta') {
          const resposta: RespostaMensagem = JSON.parse(event.data)
          setPerguntas((lista) =>
            lista.map((p) =>
              p.correlationId === resposta.correlationId
                ? { ...p, resposta: resposta.texto, erro: resposta.erro }
                : p,
            ),
          )
        }
      },
      onclose() {
        // O servidor fechou a conexão: lança erro para reconectar
        setConectado(false)
        throw new Error('Conexão fechada')
      },
      onerror(err) {
        setConectado(false)
        if (err instanceof ErroFatal) {
          onLogout()
          throw err // para de tentar
        }
        return 2000 // tenta reconectar em 2 segundos
      },
    }).catch(() => {})

    return () => controller.abort()
  }, [token, onLogout])

  async function perguntar(event: FormEvent) {
    event.preventDefault()
    if (!texto.trim()) return
    try {
      const pergunta = await enviarPergunta(token, texto)
      setPerguntas((lista) => [...lista, pergunta])
      setTexto('')
    } catch (e) {
      alert((e as Error).message)
    }
  }

  return (
    <div className="tutoria">
      <header>
        <h1>Tutoria com IA</h1>
        <span>
          {username} ({conectado ? 'conectado' : 'desconectado'})
          <button onClick={onLogout}>Sair</button>
        </span>
      </header>

      <ul>
        {perguntas.map((p) => (
          <li key={p.correlationId}>
            <p className="pergunta">{p.texto}</p>
            {p.resposta === undefined ? (
              <p className="aguardando">Aguardando resposta do tutor...</p>
            ) : (
              <p className={p.erro ? 'erro' : 'resposta'}>{p.resposta}</p>
            )}
          </li>
        ))}
      </ul>

      <form onSubmit={perguntar}>
        <input
          value={texto}
          onChange={(e) => setTexto(e.target.value)}
          placeholder="Digite sua pergunta. Ex: O que é escopo?"
        />
        <button type="submit">Perguntar</button>
      </form>
    </div>
  )
}

export default Tutoria
