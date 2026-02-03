package com.cnpjmanager.exception;

import org.springframework.http.HttpStatus;

/**
 * Exceção para recursos duplicados.
 */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }

    public DuplicateResourceException(String resourceName, String field, String value) {
        super(String.format("%s já existe com %s: %s", resourceName, field, value), HttpStatus.CONFLICT);
    }
}
