package br.uff.tutoria.gateway.controller;

import br.uff.tutoria.gateway.dto.PerguntaMensagem;
import br.uff.tutoria.gateway.dto.PerguntaRequest;
import br.uff.tutoria.gateway.service.PerguntaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("perguntas")
public class PerguntaController {

    private final PerguntaService perguntaService;

    @PostMapping   // POST para http://localhost:8080/perguntas
    @ResponseStatus(HttpStatus.ACCEPTED)  // 202: aceita, a resposta chega depois via SSE
    public PerguntaMensagem enviarPergunta(@AuthenticationPrincipal Jwt jwt,
                                           @RequestBody PerguntaRequest perguntaRequest) {
        return perguntaService.enviarPergunta(jwt.getSubject(), perguntaRequest.texto());
    }
}
