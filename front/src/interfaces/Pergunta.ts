export interface Pergunta {
  correlationId: string;
  idUsuario: number;
  texto: string;
  resposta?: string;
  erro?: boolean;
}
