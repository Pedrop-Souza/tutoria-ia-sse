import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { fetchEventSource } from "@microsoft/fetch-event-source";
import type { RespostaMensagem } from "../interfaces/RespostaMensagem";
import useLoginStore from "../store/LoginStore";
import useTokenStore from "../store/TokenStore";
import usePerguntaStore from "../store/usePerguntaStore";

// Erro que interrompe as tentativas de reconexão (token inválido ou expirado)
class ErroFatal extends Error {}

// Abre o stream SSE de respostas do usuário logado. O EventSource nativo não permite
// enviar headers, por isso usamos fetchEventSource, que envia o token no Authorization.
const useRespostasStream = () => {
  const token = useTokenStore((s) => s.tokenResponse.token);
  const setTokenResponse = useTokenStore((s) => s.setTokenResponse);
  const setMsg = useLoginStore((s) => s.setMsg);
  const registrarResposta = usePerguntaStore((s) => s.registrarResposta);
  const setConectado = usePerguntaStore((s) => s.setConectado);
  const navigate = useNavigate();

  useEffect(() => {
    const controller = new AbortController();

    fetchEventSource("http://localhost:8080/respostas/stream", {
      headers: { Authorization: `Bearer ${token}` },
      signal: controller.signal,
      openWhenHidden: true,
      async onopen(response) {
        if (response.status === 401) {
          throw new ErroFatal("Token inválido ou expirado");
        }
        if (!response.ok) {
          throw new Error("Erro ao conectar"); // cai no onerror e tenta de novo
        }
        setConectado(true);
      },
      onmessage(event) {
        if (event.event === "resposta") {
          const resposta: RespostaMensagem = JSON.parse(event.data);
          registrarResposta(resposta);
        }
      },
      onclose() {
        // O servidor fechou a conexão: lança erro para reconectar
        setConectado(false);
        throw new Error("Conexão fechada");
      },
      onerror(err) {
        setConectado(false);
        if (err instanceof ErroFatal) {
          // Mesmo tratamento do 401 em useFetchWithAuth
          setMsg("Efetue login para acessar este recurso.");
          setTokenResponse({ token: "", idUsuario: 0, nome: "", role: "" });
          navigate("/login");
          throw err; // para de tentar
        }
        return 2000; // tenta reconectar em 2 segundos
      },
    }).catch(() => {});

    return () => {
      controller.abort();
      setConectado(false);
    };
  }, [token, setTokenResponse, setMsg, registrarResposta, setConectado, navigate]);
};
export default useRespostasStream;
