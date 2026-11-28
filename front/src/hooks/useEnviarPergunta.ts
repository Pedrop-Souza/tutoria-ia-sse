import { useMutation } from "@tanstack/react-query";
import type { Pergunta } from "../interfaces/Pergunta";
import type { PerguntaRequest } from "../interfaces/PerguntaRequest";
import usePerguntaStore from "../store/usePerguntaStore";
import useFetchWithAuth, { type FetchWithAuth } from "./useFetchWithAuth";
import isErrorResponse from "../util/isErrorResponse";

const enviarPergunta = async (
  perguntaRequest: PerguntaRequest, fetchWithAuth: FetchWithAuth): Promise<Pergunta> => {

  // O gateway responde 202 (ACCEPTED) com o correlationId. A resposta chega depois via SSE.
  const response = await fetchWithAuth("http://localhost:8080/perguntas", {
    method: "POST",
    headers: {
      "Content-type": "Application/json",
    },
    body: JSON.stringify(perguntaRequest),
  });
  if (!response.ok) {
    const error: unknown = await response.json();
    if (isErrorResponse(error)) {
      // Quando ocorre um BAD_REQUEST (pergunta não informada).
      throw error;
    }
    throw new Error(
      "Ocorreu um erro ao enviar a pergunta. Status code: " + response.status,
    );
  }
  return await response.json();
};

const useEnviarPergunta = () => {
  const { fetchWithAuth } = useFetchWithAuth();

  return useMutation({
    mutationFn: (perguntaRequest: PerguntaRequest) => enviarPergunta(perguntaRequest, fetchWithAuth),
    onSuccess: (pergunta: Pergunta) => {
      usePerguntaStore.getState().adicionarPergunta(pergunta);
    },
  });
};
export default useEnviarPergunta;
