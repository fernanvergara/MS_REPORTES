package co.com.sti.api.exceptions;

import co.com.sti.usecase.exceptions.ReportOperationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@Order(-2)
public class GlobalExceptionHandler {

    @ExceptionHandler(ReportOperationException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Mono<ServerResponse> handleReporteNoDisponibleException(ReportOperationException ex) {
        // En el log se registra el stack trace completo para el desarrollador
        log.error("Ocurrió un error en la conexión o la tabla de DynamoDB: {}", ex.getMessage(), ex);
        Map<String, String> errorMessage = new HashMap<>();
        errorMessage.put("message", ex.getMessage());
        return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(errorMessage);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ServerResponse> handleGenericException(Exception ex) {
        log.error("Ocurrió un error inesperado en la API: {}", ex.getMessage(), ex);
        Map<String, String> errorMessage = new HashMap<>();
        errorMessage.put("message", "Error interno del servidor. Por favor, intente de nuevo más tarde.");
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(errorMessage);
    }

}
