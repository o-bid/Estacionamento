package com.estacionamento.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Corpo padrão de erro da API.
 *
 * @param status  código HTTP
 * @param message mensagem legível
 * @param errors  detalhes de validação por campo (opcional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(int status, String message, Map<String, String> errors) {

    public ErrorResponse(int status, String message) {
        this(status, message, null);
    }
}
