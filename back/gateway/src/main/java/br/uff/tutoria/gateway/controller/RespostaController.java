package br.uff.tutoria.gateway.controller;

import br.uff.tutoria.gateway.service.SseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@CrossOrigin("http://localhost:5173")
@RestController
@RequestMapping("respostas")
public class RespostaController {

    @Autowired
    private SseService sseService;

    // GET para http://localhost:8080/respostas/stream (com header Authorization: Bearer <token>)
    // O stream fica vinculado ao usuário do token: cada um só recebe as próprias respostas
    @GetMapping(path = "stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter conectar(@AuthenticationPrincipal Long idUsuario) {
        return sseService.conectar(idUsuario);
    }
}
