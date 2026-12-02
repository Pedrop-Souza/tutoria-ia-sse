package br.uff.tutoria.worker.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TutorService {

    // O Spring AI cria o ChatClient.Builder já configurado para a LLM escolhida em
    // spring.ai.model.chat (Groq ou Ollama)
    @Autowired
    private ChatClient.Builder chatClientBuilder;

    @Value("${tutor.retry.maxTentativas}")
    private int maxTentativas;

    @Value("${tutor.retry.esperaEntreTentativas}")
    private long esperaEntreTentativas;

    // Enriquecimento (prompt engineering): envolve a pergunta numa máscara de sistema
    private String montarPrompt(String pergunta) {
        return "Levando em conta que você é um tutor acadêmico de Ciência da Computação, " +
               "responda de forma didática e em português à seguinte pergunta: " + pergunta;
    }

    // Chamada bloqueante à LLM, com retry: se falhar, espera 2s e tenta de novo
    public String responder(String pergunta) {
        String prompt = montarPrompt(pergunta);
        RuntimeException ultimoErro = null;
        for (int tentativa = 1; tentativa <= maxTentativas; tentativa++) {
            try {
                return chatClientBuilder.build()
                    .prompt()
                    .user(prompt)
                    .call()
                    .content();
            }
            catch(RuntimeException e) {
                System.out.println("***** Falha ao chamar a LLM (tentativa " + tentativa + " de " +
                                   maxTentativas + "): " + e.getMessage());
                ultimoErro = e;
                if (tentativa < maxTentativas) {
                    esperar();
                }
            }
        }
        throw new RuntimeException("A LLM não respondeu após " + maxTentativas + " tentativas", ultimoErro);
    }

    private void esperar() {
        try {
            Thread.sleep(esperaEntreTentativas);
        }
        catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
