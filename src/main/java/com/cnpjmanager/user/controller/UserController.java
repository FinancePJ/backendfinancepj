package com.cnpjmanager.user.controller;

import com.cnpjmanager.security.SecurityUtils;
import com.cnpjmanager.user.dto.UpdateUserRequest;
import com.cnpjmanager.user.dto.UserResponse;
import com.cnpjmanager.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller de usuários.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public UserController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    /**
     * GET /api/users/me
     * Retorna os dados do usuário autenticado.
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile() {
        UserResponse response = userService.getUser(securityUtils.getCurrentUser());
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/users/me
     * Atualiza os dados do usuário autenticado.
     */
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userService.updateUser(securityUtils.getCurrentUser(), request);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/users/me
     * Desativa a conta do usuário autenticado.
     */
    @DeleteMapping("/me")
    public ResponseEntity<Map<String, String>> deactivateAccount() {
        userService.deactivateUser(securityUtils.getCurrentUser());
        return ResponseEntity.ok(Map.of("message", "Conta desativada com sucesso"));
    }
}
