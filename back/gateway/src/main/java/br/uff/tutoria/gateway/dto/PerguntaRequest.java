package br.uff.tutoria.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PerguntaRequest {
    @NotBlank(message = "O 'texto' da pergunta deve ser informado")
    private String texto;
}
