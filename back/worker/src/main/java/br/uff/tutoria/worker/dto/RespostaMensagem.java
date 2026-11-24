package br.uff.tutoria.worker.dto;

// Mensagem publicada em respostas.queue (com o mesmo correlationId da pergunta)
public record RespostaMensagem(String correlationId,
                               String usuario,
                               String texto,
                               boolean erro) {
}
