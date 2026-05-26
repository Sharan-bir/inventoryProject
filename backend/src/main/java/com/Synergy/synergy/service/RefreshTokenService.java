package com.Synergy.synergy.service;

import com.Synergy.synergy.dto.AuthDTO.AuthResponse;
import com.Synergy.synergy.dto.AuthDTO.RefreshTokenRequest;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.exception.BadRequestException;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.UserRepository;
import com.Synergy.synergy.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Synergy.synergy.dto.ApiResponse;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    @Transactional
    public String createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String refreshToken = UUID.randomUUID().toString();
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(LocalDateTime.now().plusDays(7));

        userRepository.save(user);

        // Generate JWT refresh token
        return jwtUtils.generateRefreshToken(user.getEmail(), user.getId());
    }

    @Transactional
    public ApiResponse<AuthResponse> refreshToken(RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();

            if (!jwtUtils.validateJwtToken(refreshToken)) {
                throw new BadRequestException("Invalid refresh token");
            }

            if (!jwtUtils.isRefreshToken(refreshToken)) {
                throw new BadRequestException("Invalid token type");
            }

            Long userId = jwtUtils.getUserIdFromJwtToken(refreshToken);

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if (!user.getIsActive()) {
                throw new BadRequestException("Account is deactivated");
            }

            if (user.getRefreshTokenExpiry() == null || user.getRefreshTokenExpiry().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Refresh token is expired");
            }

            // Generate new access token
            String newAccessToken = jwtUtils.generateTokenFromEmail(
                    user.getEmail(),
                    user.getId(),
                    user.getRole().name()
            );

            // Generate new refresh token
            String newRefreshToken = createRefreshToken(user.getId());

            AuthResponse response = AuthResponse.builder()
                    .token(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .id(user.getId())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .isActive(user.getIsActive())
                    .emailVerified(user.getEmailVerified())
                    .build();

            return ApiResponse.success("Token refreshed successfully", response, HttpStatus.OK.value());

        } catch (BadRequestException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during token refresh: ", e);
            throw new BadRequestException("Failed to refresh token");
        }
    }

    @Transactional
    public void revokeRefreshToken(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            user.setRefreshToken(null);
            user.setRefreshTokenExpiry(null);
            userRepository.save(user);

        } catch (Exception e) {
            log.error("Error revoking refresh token: ", e);
            throw new RuntimeException("Failed to revoke refresh token");
        }
    }

    @Transactional
    public void cleanupExpiredTokens() {
        // This method can be called by a scheduled task to clean up expired tokens
        try {
            userRepository.findAll().forEach(user -> {
                if (user.getRefreshTokenExpiry() != null &&
                        user.getRefreshTokenExpiry().isBefore(LocalDateTime.now())) {
                    user.setRefreshToken(null);
                    user.setRefreshTokenExpiry(null);
                    userRepository.save(user);
                }
            });
            log.info("Cleaned up expired refresh tokens");
        } catch (Exception e) {
            log.error("Error cleaning up expired tokens: ", e);
        }
    }
}
