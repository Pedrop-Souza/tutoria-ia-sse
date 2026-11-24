export const API_URL = 'http://localhost:8080'

export interface Pergunta {
  correlationId: string
  texto: string
  resposta?: string
  erro?: boolean
}

export interface RespostaMensagem {
  correlationId: string
  usuario: string
  texto: string
  erro: boolean
}

export async function login(username: string, password: string): Promise<string> {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  })
  if (!response.ok) {
    throw new Error('Usuário ou senha inválidos')
  }
  const data = await response.json()
  return data.token
}

export async function enviarPergunta(token: string, texto: string): Promise<Pergunta> {
  const response = await fetch(`${API_URL}/perguntas`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({ texto }),
  })
  if (!response.ok) {
    throw new Error('Erro ao enviar a pergunta')
  }
  return response.json()
}
