package com.estacionamento.web.handler;

import com.estacionamento.domain.exception.DomainException;
import com.estacionamento.domain.exception.InvalidVehiclePlateException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyExistsException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotFoundException;
import com.estacionamento.domain.exception.ParkingSpotNotReservedException;
import com.estacionamento.web.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratamento centralizado de exceções da API.
 *
 * <p>Exceções de domínio viram respostas HTTP previsíveis (400/404/409); erros inesperados
 * são registrados em log e respondidos com mensagem genérica, sem expor detalhes internos.</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ParkingSpotNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ParkingSpotNotFoundException ex) {
        log.warn("Vaga não encontrada: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler({ParkingSpotAlreadyReservedException.class, ParkingSpotNotReservedException.class})
    public ResponseEntity<ErrorResponse> handleConflict(DomainException ex) {
        log.warn("Conflito de estado de vaga: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage()));
    }

    @ExceptionHandler(ParkingSpotAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(ParkingSpotAlreadyExistsException ex) {
        log.warn("Número de vaga duplicado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage()));
    }

    @ExceptionHandler(InvalidVehiclePlateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPlate(InvalidVehiclePlateException ex) {
        log.warn("Placa inválida: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        log.warn("Erro de validação: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Erro de validação", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.warn("Corpo da requisição inválido: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Corpo da requisição inválido"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Erro não tratado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Erro interno do servidor"));
    }
}
