package com.financeflow.backend.controller;

import com.financeflow.backend.dto.UpdatePasswordRequest;
import com.financeflow.backend.dto.UpdateProfileRequest;
import com.financeflow.backend.dto.UserProfileResponse;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.mapper.UserMapper;
import com.financeflow.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuários / Perfil", description = "Endpoints para gerenciamento do perfil do usuário, senhas e avatares")
public class UserController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public UserController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @GetMapping("/profile")
    @Operation(summary = "Obter dados do perfil do usuário autenticado")
    public ResponseEntity<UserProfileResponse> getProfile() {
        User user = authService.getAuthenticatedUser();
        return ResponseEntity.ok(userMapper.toProfileResponse(user));
    }

    @PutMapping("/profile")
    @Operation(summary = "Atualizar informações cadastrais do perfil (nome/email)")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        User updated = authService.updateProfile(request);
        return ResponseEntity.ok(userMapper.toProfileResponse(updated));
    }

    @PutMapping("/password")
    @Operation(summary = "Alterar senha do usuário autenticado")
    public ResponseEntity<Void> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
        authService.updatePassword(request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/avatar")
    @Operation(summary = "Atualizar foto de perfil (avatar em formato Base64)")
    public ResponseEntity<UserProfileResponse> updateAvatar(@RequestBody Map<String, String> payload) {
        String avatarUrl = payload.get("avatarUrl");
        User updated = authService.updateAvatar(avatarUrl);
        return ResponseEntity.ok(userMapper.toProfileResponse(updated));
    }

    @DeleteMapping("/account")
    @Operation(summary = "Excluir conta permanentemente")
    public ResponseEntity<Void> deleteAccount() {
        authService.deleteAccount();
        return ResponseEntity.noContent().build();
    }
}
