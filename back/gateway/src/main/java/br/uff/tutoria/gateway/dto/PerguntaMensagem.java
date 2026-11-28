package br.uff.tutoria.gateway.dto;

// Mensagem publicada em perguntas.queue
public record PerguntaMensagem(String correlationId,
                               Long idUsuario,
                               String texto) {
}
