package com.financeflow.backend.service;

import com.financeflow.backend.dto.*;
import com.financeflow.backend.entity.RefreshToken;
import com.financeflow.backend.entity.User;
import com.financeflow.backend.exception.BadRequestException;
import com.financeflow.backend.exception.ResourceNotFoundException;
import com.financeflow.backend.exception.TokenRefreshException;
import com.financeflow.backend.repository.UserRepository;
import com.financeflow.backend.security.CustomUserDetails;
import com.financeflow.backend.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RefreshTokenService refreshTokenService,
            AuthenticationManager authenticationManager,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
        this.authenticationManager = authenticationManager;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Erro: O email já está em uso!");
        }

        User user = User.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .senha(passwordEncoder.encode(request.getSenha()))
                .build();

        User savedUser = userRepository.save(user);
        auditLogService.log("USER_REGISTER", "Usuário cadastrado com email: " + savedUser.getEmail(), savedUser);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String jwt = jwtUtil.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

        return AuthResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .id(savedUser.getId())
                .nome(savedUser.getNome())
                .email(savedUser.getEmail())
                .avatarUrl(savedUser.getAvatarUrl())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        String jwt = jwtUtil.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        auditLogService.log("USER_LOGIN", "Login efetuado com sucesso", user);

        return AuthResponse.builder()
                .token(jwt)
                .refreshToken(refreshToken.getToken())
                .id(user.getId())
                .nome(user.getNome())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }

    @Transactional
    public TokenRefreshResponse refresh(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    CustomUserDetails userDetails = new CustomUserDetails(user);
                    String token = jwtUtil.generateToken(userDetails);
                    // Rotate the refresh token
                    RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());
                    return new TokenRefreshResponse(token, newRefreshToken.getToken());
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "Refresh token não está cadastrado!"));
    }

    @Transactional
    public void logout() {
        User user = getAuthenticatedUser();
        refreshTokenService.deleteByUserId(user.getId());
        auditLogService.log("USER_LOGOUT", "Logout efetuado", user);
    }

    public User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUser();
        }
        if (principal instanceof String && principal.equals("anonymousUser")) {
            throw new BadRequestException("Acesso negado: Usuário não autenticado");
        }
        throw new BadRequestException("Usuário não autenticado");
    }

    @Transactional
    public User updateProfile(UpdateProfileRequest request) {
        User currentUser = getAuthenticatedUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado"));

        if (!user.getEmail().equalsIgnoreCase(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Erro: O email já está em uso por outro usuário!");
        }

        user.setNome(request.getNome());
        user.setEmail(request.getEmail());
        User updated = userRepository.save(user);

        // Update security context with new user info
        CustomUserDetails newUserDetails = new CustomUserDetails(updated);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                newUserDetails, null, newUserDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        auditLogService.log("PROFILE_UPDATE", "Perfil atualizado (nome/email)", updated);
        return updated;
    }

    @Transactional
    public void updatePassword(UpdatePasswordRequest request) {
        User currentUser = getAuthenticatedUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado"));

        if (!passwordEncoder.matches(request.getSenhaAntiga(), user.getSenha())) {
            throw new BadRequestException("Senha antiga incorreta!");
        }

        user.setSenha(passwordEncoder.encode(request.getNovaSenha()));
        userRepository.save(user);

        auditLogService.log("PASSWORD_UPDATE", "Senha atualizada com sucesso", user);
    }

    @Transactional
    public User updateAvatar(String avatarUrlBase64) {
        User currentUser = getAuthenticatedUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado"));

        // Validate size of base64 string (max ~5MB: ~6.6M characters in base64)
        if (avatarUrlBase64 != null && avatarUrlBase64.length() > 7000000) {
            throw new BadRequestException("Tamanho do avatar excede o limite de 5MB!");
        }

        user.setAvatarUrl(avatarUrlBase64);
        User updated = userRepository.save(user);

        auditLogService.log("AVATAR_UPDATE", "Avatar de perfil atualizado", updated);
        return updated;
    }

    @Transactional
    public void deleteAccount() {
        User currentUser = getAuthenticatedUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário logado não encontrado"));

        refreshTokenService.deleteByUserId(user.getId());
        userRepository.delete(user);

        // Log to console/logs (cannot write to audit_logs database table because foreign key to user is deleted, or set to null.
        // Since foreign key is ON DELETE SET NULL, it will work!)
        auditLogService.log("ACCOUNT_DELETED", "Conta excluída permanentemente pelo email: " + user.getEmail(), null);
    }
}
