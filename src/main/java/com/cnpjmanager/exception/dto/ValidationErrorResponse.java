package com.cnpjmanager.exception.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO para respostas de erro de validação com detalhes dos campos.
 */
@Getter
@Setter
public class ValidationErrorResponse extends ErrorResponse {
    
    private Map<String, String> fieldErrors;

    public ValidationErrorResponse(LocalDateTime timestamp, int status, String error,
                                   String message, String path, Map<String, String> fieldErrors) {
        super(timestamp, status, error, message, path);
        this.fieldErrors = fieldErrors;
    }
}
