package br.uff.tutoria.gateway.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication
        (AuthenticationException e, HttpServletRequest request) {
        return criarResposta(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument
        (IllegalArgumentException e, HttpServletRequest request) {
        return criarResposta(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    private ResponseEntity<ErrorResponse> criarResposta(HttpStatus status, String mensagem,
                                                        HttpServletRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            status.name(),
            request.getMethod(),
            request.getRequestURI(),
            mensagem);
        return new ResponseEntity<>(errorResponse, status);
    }
}
