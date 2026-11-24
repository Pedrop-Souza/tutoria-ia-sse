package br.uff.tutoria.worker.dto;

// Mensagem que chega em perguntas.queue (publicada pelo Gateway)
public record PerguntaMensagem(String correlationId,
                               String usuario,
                               String texto) {
}
