package br.uff.tutoria.worker.listener;

import br.uff.tutoria.worker.config.RabbitConfig;
import br.uff.tutoria.worker.dto.PerguntaMensagem;
import br.uff.tutoria.worker.dto.RespostaMensagem;
import br.uff.tutoria.worker.service.TutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class PerguntaListener {

    private final TutorService tutorService;
    private final RabbitTemplate rabbitTemplate;

    // 1. Consome a pergunta de perguntas.queue
    @RabbitListener(queues = RabbitConfig.PERGUNTAS_QUEUE)
    public void receberPergunta(PerguntaMensagem pergunta) {
        // 2. Extrai os dados do payload
        log.info("Pergunta {} recebida do usuário {}: {}",
            pergunta.correlationId(), pergunta.usuario(), pergunta.texto());

        // 3 a 5. Monta o prompt, chama a LLM e trata erros com retry
        RespostaMensagem resposta;
        try {
            String texto = tutorService.responder(pergunta.texto());
            resposta = new RespostaMensagem(pergunta.correlationId(), pergunta.usuario(), texto, false);
        } catch (Exception e) {
            log.error("Não foi possível responder a pergunta {}", pergunta.correlationId(), e);
            resposta = new RespostaMensagem(pergunta.correlationId(), pergunta.usuario(),
                "Desculpe, o tutor está indisponível no momento. Tente novamente mais tarde.", true);
        }

        // 6. Publica a resposta (com o mesmo correlationId) em respostas.exchange
        rabbitTemplate.convertAndSend(RabbitConfig.RESPOSTAS_EXCHANGE,
                                      RabbitConfig.RESPOSTAS_ROUTING_KEY,
                                      resposta);
        log.info("Resposta {} publicada", resposta.correlationId());
    }
}
