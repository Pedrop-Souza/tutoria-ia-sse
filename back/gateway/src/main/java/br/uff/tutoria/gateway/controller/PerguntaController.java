package br.uff.tutoria.gateway.controller;

import br.uff.tutoria.gateway.dto.PerguntaMensagem;
import br.uff.tutoria.gateway.dto.PerguntaRequest;
import br.uff.tutoria.gateway.service.PerguntaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("http://localhost:5173")
@RestController
@RequestMapping("perguntas")
public class PerguntaController {

    @Autowired
    private PerguntaService perguntaService;

    // O id do usuário vem do token (veja JwtAuthenticationFilter)
    @PostMapping   // POST para http://localhost:8080/perguntas
    public ResponseEntity<PerguntaMensagem> enviarPergunta(@AuthenticationPrincipal Long idUsuario,
                                                           @Valid @RequestBody PerguntaRequest perguntaRequest) {
        PerguntaMensagem pergunta = perguntaService.enviarPergunta(idUsuario, perguntaRequest.getTexto());
        // 202 - ACCEPTED: a pergunta foi aceita, a resposta chega depois via SSE
        return new ResponseEntity<>(pergunta, HttpStatus.ACCEPTED);
    }
}
