package com.suzano.backend.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Handler global de excecoes para a API REST.
 * <p>
 * Converte excecoes em respostas HTTP padronizadas com estrutura:
 * <pre>
 * {
 *   "timestamp": "2025-03-19T10:30:00Z",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Incidente nao encontrado: uuid"
 * }
 * </pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata excecoes de recurso nao encontrado.
     *
     * @param ex excecao NotFoundException
     * @return resposta HTTP 404 com detalhes do erro
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Trata excecoes de validacao do Bean Validation.
     *
     * @param ex excecao de validacao
     * @return resposta HTTP 400 com detalhes dos campos invalidos
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        
        // Tenta pegar a primeira mensagem específica de erro se houver
        String message = fieldErrors.values().stream().findFirst().orElse("Erro de validacao");
        body.put("message", message);
        body.put("fields", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Trata excecoes de validacao do Spring 6.1+ (HandlerMethodValidationException).
     * <p>
     * No Spring Boot 3.2+, validacoes em records podem lancar esta excecao
     * em vez de MethodArgumentNotValidException.
     *
     * @param ex excecao de validacao
     * @return resposta HTTP 400 com detalhes dos campos invalidos
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, Object>> handleMethodValidation(HandlerMethodValidationException ex) {
        Map<String, String> fieldErrors = new HashMap<>();

        ex.getAllValidationResults().forEach(result -> {
            String paramName = result.getMethodParameter().getParameterName();
            result.getResolvableErrors().forEach(error -> {
                String field = paramName != null ? paramName : "unknown";
                // Tenta extrair o nome do campo do codigo de erro
                if (error.getCodes() != null && error.getCodes().length > 0) {
                    String code = error.getCodes()[0];
                    String[] parts = code.split("\\.");
                    if (parts.length > 1) {
                        field = parts[parts.length - 1];
                    }
                }
                fieldErrors.put(field, error.getDefaultMessage());
            });
        });

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        
        // Tenta pegar a primeira mensagem específica de erro se houver
        String message = fieldErrors.values().stream().findFirst().orElse("Erro de validacao");
        body.put("message", message);
        body.put("fields", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Trata excecoes de estado ilegal (ex: tentar resolver incidente ja resolvido).
     *
     * @param ex excecao IllegalStateException
     * @return resposta HTTP 409 Conflict
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Trata excecoes de integridade de dados (ex: violacao de constraint de chave estrangeira).
     *
     * @param ex excecao DataIntegrityViolationException
     * @return resposta HTTP 409 Conflict com mensagem amigavel
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(org.springframework.dao.DataIntegrityViolationException ex) {
        String message = "Não foi possível realizar a operação devido a dependências ou restrições de integridade.";
        
        // Se for erro de delecao (comum em PostgreSQL), podemos ser mais especificos
        if (ex.getMostSpecificCause().getMessage().contains("is still referenced from table")) {
           message = "Não é possível excluir este recurso, pois ele está sendo utilizado por outros registros.";
        }
        
        return buildResponse(HttpStatus.CONFLICT, message);
    }

    /**
     * Trata excecoes de argumento ilegal (ex: valores fora do range permitido).
     *
     * @param ex excecao IllegalArgumentException
     * @return resposta HTTP 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Trata exceções de credenciais inválidas (login com senha errada).
     *
     * @param ex exceção BadCredentialsException
     * @return resposta HTTP 401 Unauthorized
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos.");
    }

    /**
     * Trata payloads JSON inválidos ou enums desconhecidos no body.
     *
     * @param ex exceção de desserialização
     * @return resposta HTTP 400 padronizada
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Payload da requisição inválido");
    }

    /**
     * Trata parâmetros com tipo inválido na URL ou query string.
     *
     * @param ex exceção de conversão de tipo
     * @return resposta HTTP 400 padronizada
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String name = ex.getName() != null ? ex.getName() : "parâmetro";
        return buildResponse(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro: " + name);
    }

    /**
     * Trata parâmetros obrigatórios ausentes.
     *
     * @param ex exceção de parâmetro ausente
     * @return resposta HTTP 400 padronizada
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Parâmetro obrigatório ausente: " + ex.getParameterName());
    }

    /**
     * Trata rotas inexistentes.
     *
     * @param ex exceção de recurso/rota não encontrada
     * @return resposta HTTP 404 padronizada
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFound(NoResourceFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Rota nao encontrada");
    }

    /**
     * Trata métodos HTTP não suportados.
     *
     * @param ex exceção de método não suportado
     * @return resposta HTTP 405 padronizada
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, "Metodo HTTP nao suportado");
    }

    /**
     * Trata exceções de acesso negado (usuário sem permissão).
     *
     * @param ex exceção AccessDeniedException
     * @return resposta HTTP 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "Acesso negado");
    }

    /**
     * Constroi resposta de erro padronizada.
     *
     * @param status  status HTTP
     * @param message mensagem de erro
     * @return ResponseEntity com corpo padronizado
     */
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return ResponseEntity.status(status).body(body);
    }
}
