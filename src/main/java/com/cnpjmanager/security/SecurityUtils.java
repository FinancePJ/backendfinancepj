package com.cnpjmanager.security;

import com.cnpjmanager.exception.UnauthorizedException;
import com.cnpjmanager.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utilitário para operações de segurança.
 */
@Component
public class SecurityUtils {

    /**
     * Retorna o usuário autenticado atual.
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Usuário não autenticado");
        }

        Object principal = authentication.getPrincipal();
        
        if (principal instanceof User) {
            return (User) principal;
        }

        throw new UnauthorizedException("Usuário não autenticado");
    }

    /**
     * Retorna o ID do usuário autenticado atual.
     */
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * Verifica se há um usuário autenticado.
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() 
               && authentication.getPrincipal() instanceof User;
    }
}
