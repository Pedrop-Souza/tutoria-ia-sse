package br.uff.tutoria.gateway.service;

import br.uff.tutoria.gateway.config.RabbitConfig;
import br.uff.tutoria.gateway.dto.PerguntaMensagem;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PerguntaService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // O Gateway NÃO chama a LLM: apenas publica a pergunta na fila e retorna
    public PerguntaMensagem enviarPergunta(Long idUsuario, String texto) {
        PerguntaMensagem pergunta = new PerguntaMensagem(UUID.randomUUID().toString(), idUsuario, texto);
        rabbitTemplate.convertAndSend(RabbitConfig.PERGUNTAS_EXCHANGE,
                                      RabbitConfig.PERGUNTAS_ROUTING_KEY,
                                      pergunta);
        return pergunta;
    }
}
