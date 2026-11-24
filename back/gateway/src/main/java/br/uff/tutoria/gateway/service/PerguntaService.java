package br.uff.tutoria.gateway.service;

import br.uff.tutoria.gateway.config.RabbitConfig;
import br.uff.tutoria.gateway.dto.PerguntaMensagem;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PerguntaService {

    private final RabbitTemplate rabbitTemplate;

    // O Gateway NÃO chama a LLM: apenas publica a pergunta na fila e retorna
    public PerguntaMensagem enviarPergunta(String usuario, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("A pergunta não pode ser vazia.");
        }
        PerguntaMensagem pergunta = new PerguntaMensagem(UUID.randomUUID().toString(), usuario, texto);
        rabbitTemplate.convertAndSend(RabbitConfig.PERGUNTAS_EXCHANGE,
                                      RabbitConfig.PERGUNTAS_ROUTING_KEY,
                                      pergunta);
        return pergunta;
    }
}
