package br.uff.tutoria.gateway.controller;

import br.uff.tutoria.gateway.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RequiredArgsConstructor
@RestController
@RequestMapping("respostas")
public class RespostaController {

    private final SseService sseService;

    // GET para http://localhost:8080/respostas/stream (com header Authorization: Bearer <token>)
    // O stream fica vinculado ao usuário do token: cada um só recebe as próprias respostas
    @GetMapping(path = "stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter conectar(@AuthenticationPrincipal Jwt jwt) {
        return sseService.conectar(jwt.getSubject());
    }
}
