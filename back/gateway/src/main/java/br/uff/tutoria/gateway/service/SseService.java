package br.uff.tutoria.gateway.service;

import br.uff.tutoria.gateway.dto.RespostaMensagem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseService {

    // Um SseEmitter (conexão HTTP aberta) por usuário autenticado
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter conectar(String usuario) {
        SseEmitter emitter = new SseEmitter(0L);  // 0 = sem timeout
        emitter.onCompletion(() -> emitters.remove(usuario, emitter));
        emitter.onTimeout(() -> emitters.remove(usuario, emitter));
        emitter.onError(e -> emitters.remove(usuario, emitter));
        emitters.put(usuario, emitter);

        try {
            emitter.send(SseEmitter.event().name("conectado").data(usuario));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
        log.info("Usuário {} conectado ao SSE", usuario);
        return emitter;
    }

    public void enviarResposta(RespostaMensagem resposta) {
        SseEmitter emitter = emitters.get(resposta.usuario());
        if (emitter == null) {
            log.warn("Usuário {} não está conectado. Resposta {} descartada.",
                resposta.usuario(), resposta.correlationId());
            return;
        }
        try {
            // Gera no stream: "event:resposta\ndata:{...json...}\n\n"
            emitter.send(SseEmitter.event().name("resposta").data(resposta));
        } catch (IOException e) {
            emitters.remove(resposta.usuario(), emitter);
            emitter.completeWithError(e);
        }
    }
}
