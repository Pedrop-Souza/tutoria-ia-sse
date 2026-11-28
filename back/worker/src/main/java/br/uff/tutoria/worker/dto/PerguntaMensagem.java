package br.uff.tutoria.worker.dto;

// Mensagem que chega em perguntas.queue (publicada pelo Gateway)
public record PerguntaMensagem(String correlationId,
                               Long idUsuario,
                               String texto) {
}
