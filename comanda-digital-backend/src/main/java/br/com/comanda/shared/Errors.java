package br.com.comanda.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import tools.jackson.databind.ObjectMapper;

@RestControllerAdvice
public class Errors {
    private static final Logger log = LoggerFactory.getLogger(Errors.class);
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Problem(String code, String message, Map<String, String> fields) {}

    public static final Problem INVALID = new Problem("INVALID_SESSION", "Sessão inválida. Entre novamente.", null);
    public static final Problem UNAVAILABLE = new Problem("UNAVAILABLE", "Serviço indisponível. Tente novamente.", null);

    public static void write(HttpServletResponse response, int status, Problem problem, ObjectMapper mapper) throws IOException {
        if (response.isCommitted()) return;
        response.setStatus(status);
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "private, no-store");
        mapper.writeValue(response.getOutputStream(), problem);
    }

    public static ResponseEntity<Problem> validation(Map<String, String> fields) {
        return ResponseEntity.badRequest().body(new Problem("VALIDATION_ERROR", "Confira os dados informados.", fields));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problem> invalid(MethodArgumentNotValidException ex) {
        var fields = new LinkedHashMap<String, String>();
        ex.getBindingResult().getFieldErrors().forEach(e -> fields.put(e.getField(), "Confira este campo."));
        return validation(fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Problem> malformed() {
        return validation(null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Problem> unsupported() {
        return ResponseEntity.status(415).body(new Problem("UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON.", null));
    }

    @ExceptionHandler(ApiFailure.class)
    ResponseEntity<Problem> rejected(ApiFailure ex) {
        if (ex.status==429) return ResponseEntity.status(429).header("Retry-After","5").body(ex.problem);
        return ResponseEntity.status(ex.status).body(ex.problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> failure(Exception ex, jakarta.servlet.http.HttpServletRequest request, HttpServletResponse response) {
        if (response.isCommitted() || Boolean.TRUE.equals(request.getAttribute("admittedStream")) &&
                (request.getDispatcherType()==jakarta.servlet.DispatcherType.ASYNC ||
                 request.getDispatcherType()==jakarta.servlet.DispatcherType.ERROR)) return null;
        return serverFailure(ex);
    }

    public static ResponseEntity<Problem> serverFailure(Exception ex) {
        // A mensagem e a cadeia de causas podem conter parâmetros da requisição ou do SQL.
        log.error("Falha no servidor ({})", ex.getClass().getName());
        if (ex instanceof DataAccessException || ex instanceof CannotCreateTransactionException) {
            return ResponseEntity.status(503).body(UNAVAILABLE);
        }
        return ResponseEntity.status(500).body(new Problem("INTERNAL_ERROR", "Erro interno. Tente novamente.", null));
    }
}
