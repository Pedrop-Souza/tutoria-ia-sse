package br.uff.tutoria.gateway.listener;

import br.uff.tutoria.gateway.config.RabbitConfig;
import br.uff.tutoria.gateway.dto.RespostaMensagem;
import br.uff.tutoria.gateway.service.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class RespostaListener {

    private final SseService sseService;

    // AMQP -> SseEmitter: consome a resposta do Worker e envia ao React
    @RabbitListener(queues = RabbitConfig.RESPOSTAS_QUEUE)
    public void receberResposta(RespostaMensagem resposta) {
        log.info("Resposta {} recebida para o usuário {}", resposta.correlationId(), resposta.usuario());
        sseService.enviarResposta(resposta);
    }
}
