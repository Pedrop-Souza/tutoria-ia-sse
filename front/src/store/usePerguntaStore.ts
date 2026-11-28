import { create } from "zustand";
import type { Pergunta } from "../interfaces/Pergunta";
import type { RespostaMensagem } from "../interfaces/RespostaMensagem";

interface PerguntaStore {
    perguntas: Pergunta[];
    conectado: boolean;

    adicionarPergunta: (pergunta: Pergunta) => void;
    registrarResposta: (resposta: RespostaMensagem) => void;
    limparPerguntas: () => void;
    setConectado: (conectado: boolean) => void;
}

const usePerguntaStore = create<PerguntaStore>((set) => ({
    perguntas: [],
    conectado: false,

    adicionarPergunta: (novaPergunta: Pergunta) => set((s) => ({perguntas: [...s.perguntas, novaPergunta]})),
    // A resposta é ligada à pergunta pelo correlationId
    registrarResposta: (resposta: RespostaMensagem) => set((s) => ({
        perguntas: s.perguntas.map((p) =>
            p.correlationId === resposta.correlationId
                ? {...p, resposta: resposta.texto, erro: resposta.erro}
                : p)
    })),
    limparPerguntas: () => set(() => ({perguntas: []})),
    setConectado: (novoConectado: boolean) => set(() => ({conectado: novoConectado}))
}))
export default usePerguntaStore;
