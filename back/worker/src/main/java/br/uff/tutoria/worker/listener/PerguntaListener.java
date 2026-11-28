package br.uff.tutoria.worker.listener;

import br.uff.tutoria.worker.config.RabbitConfig;
import br.uff.tutoria.worker.dto.PerguntaMensagem;
import br.uff.tutoria.worker.dto.RespostaMensagem;
import br.uff.tutoria.worker.service.TutorService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PerguntaListener {

    @Autowired
    private TutorService tutorService;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 1. Consome a pergunta de perguntas.queue
    @RabbitListener(queues = RabbitConfig.PERGUNTAS_QUEUE)
    public void receberPergunta(PerguntaMensagem pergunta) {
        // 2. Extrai os dados do payload
        System.out.println("***** Pergunta " + pergunta.correlationId() + " recebida do usuário " +
                           pergunta.idUsuario() + ": " + pergunta.texto());

        // 3 a 5. Monta o prompt, chama a LLM e trata erros com retry
        RespostaMensagem resposta;
        try {
            String texto = tutorService.responder(pergunta.texto());
            resposta = new RespostaMensagem(pergunta.correlationId(), pergunta.idUsuario(), texto, false);
        }
        catch(Exception e) {
            System.out.println("***** Não foi possível responder a pergunta " + pergunta.correlationId() +
                               ": " + e.getMessage());
            resposta = new RespostaMensagem(pergunta.correlationId(), pergunta.idUsuario(),
                "Desculpe, o tutor está indisponível no momento. Tente novamente mais tarde.", true);
        }

        // 6. Publica a resposta (com o mesmo correlationId) em respostas.exchange,
        //    com a routing key do usuário: respostas.<idUsuario>
        String routingKey = RabbitConfig.RESPOSTAS_ROUTING_KEY + resposta.idUsuario();
        rabbitTemplate.convertAndSend(RabbitConfig.RESPOSTAS_EXCHANGE,
                                      routingKey,
                                      resposta);
        System.out.println("***** Resposta " + resposta.correlationId() + " publicada com a routing key " +
                           routingKey);
    }
}
