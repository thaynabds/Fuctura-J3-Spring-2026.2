package br.com.fuctura.biblioteca.sabado.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalException {

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<StandardError> objectNotFoundException(ObjectNotFoundException e,
                                                                 HttpServletRequest request) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<StandardError> conflitoException(ConflitoException e,
                                                           HttpServletRequest request) {
        return erro(HttpStatus.CONFLICT, e.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<StandardError> illegalArgumentException(IllegalArgumentException e,
                                                                  HttpServletRequest request) {
        return erro(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    // Não devolve a mensagem original do banco, que pode expor detalhes internos (SQL, nomes de tabelas)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<StandardError> dataIntegrityViolationException(DataIntegrityViolationException e,
                                                                         HttpServletRequest request) {
        return erro(HttpStatus.CONFLICT,
                "Operação não permitida pela integridade dos dados.", request);
    }

    private ResponseEntity<StandardError> erro(HttpStatus status, String mensagem, HttpServletRequest request) {
        StandardError se = new StandardError(LocalDateTime.now(), status.value(), mensagem, request.getRequestURI());
        return ResponseEntity.status(status).body(se);
    }
}
