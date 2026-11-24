package br.uff.tutoria.worker.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TutorService {

    private static final int MAX_TENTATIVAS = 3;
    private static final long ESPERA_ENTRE_TENTATIVAS_MS = 2000;

    private final ChatClient chatClient;

    // O Spring AI cria o ChatClient.Builder já configurado para o Ollama
    public TutorService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // Enriquecimento (prompt engineering): envolve a pergunta numa máscara de sistema
    private String montarPrompt(String pergunta) {
        return "Levando em conta que você é um tutor acadêmico de Ciência da Computação, " +
               "responda de forma didática e em português à seguinte pergunta: " + pergunta;
    }

    // Chamada bloqueante à LLM, com retry: se falhar, espera 2s e tenta de novo
    public String responder(String pergunta) {
        String prompt = montarPrompt(pergunta);
        for (int tentativa = 1; ; tentativa++) {
            try {
                return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            } catch (Exception e) {
                log.warn("Falha ao chamar a LLM (tentativa {} de {}): {}",
                    tentativa, MAX_TENTATIVAS, e.getMessage());
                if (tentativa == MAX_TENTATIVAS) {
                    throw new RuntimeException("A LLM não respondeu após " + MAX_TENTATIVAS + " tentativas", e);
                }
                try {
                    Thread.sleep(ESPERA_ENTRE_TENTATIVAS_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ie);
                }
            }
        }
    }
}
