package br.uff.tutoria.gateway.service;

import br.uff.tutoria.gateway.dto.RespostaMensagem;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    // Um SseEmitter (conexão HTTP aberta) por usuário autenticado (chave = id do usuário)
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter conectar(Long idUsuario) {
        SseEmitter emitter = new SseEmitter(0L);  // 0 = sem timeout
        emitter.onCompletion(() -> emitters.remove(idUsuario, emitter));
        emitter.onTimeout(() -> emitters.remove(idUsuario, emitter));
        emitter.onError(e -> emitters.remove(idUsuario, emitter));
        emitters.put(idUsuario, emitter);

        try {
            emitter.send(SseEmitter.event().name("conectado").data(idUsuario));
        }
        catch(IOException e) {
            emitter.completeWithError(e);
        }
        System.out.println("***** Usuário " + idUsuario + " conectado ao SSE");
        return emitter;
    }

    public void enviarResposta(RespostaMensagem resposta) {
        SseEmitter emitter = emitters.get(resposta.idUsuario());
        if (emitter == null) {
            System.out.println("***** Usuário " + resposta.idUsuario() + " não está conectado. Resposta " +
                               resposta.correlationId() + " descartada.");
            return;
        }
        try {
            // Gera no stream: "event:resposta\ndata:{...json...}\n\n"
            emitter.send(SseEmitter.event().name("resposta").data(resposta));
        }
        catch(IOException e) {
            emitters.remove(resposta.idUsuario(), emitter);
            emitter.completeWithError(e);
        }
    }
}
