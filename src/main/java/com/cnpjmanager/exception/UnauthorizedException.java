package com.cnpjmanager.exception;

import org.springframework.http.HttpStatus;

/**
 * Exceção para acesso não autorizado.
 */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }

    public UnauthorizedException() {
        super("Acesso não autorizado", HttpStatus.UNAUTHORIZED);
    }
}
