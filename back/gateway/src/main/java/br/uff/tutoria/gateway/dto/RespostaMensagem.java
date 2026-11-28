package br.uff.tutoria.gateway.dto;

// Mensagem que chega em respostas.queue (publicada pelo Worker)
public record RespostaMensagem(String correlationId,
                               Long idUsuario,
                               String texto,
                               boolean erro) {
}
