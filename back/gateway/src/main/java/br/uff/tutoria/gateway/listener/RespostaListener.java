package br.uff.tutoria.gateway.listener;

import br.uff.tutoria.gateway.config.RabbitConfig;
import br.uff.tutoria.gateway.dto.RespostaMensagem;
import br.uff.tutoria.gateway.service.SseService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RespostaListener {

    @Autowired
    private SseService sseService;

    // AMQP -> SseEmitter: consome a resposta do Worker e envia ao React
    @RabbitListener(queues = RabbitConfig.RESPOSTAS_QUEUE)
    public void receberResposta(RespostaMensagem resposta) {
        System.out.println("***** Resposta " + resposta.correlationId() +
                           " recebida para o usuário " + resposta.idUsuario());
        sseService.enviarResposta(resposta);
    }
}
