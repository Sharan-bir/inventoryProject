package com.Synergy.synergy.service;

import com.Synergy.synergy.config.JwtProperties;
import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.AuthDTO.*;
import com.Synergy.synergy.entity.User;
import com.Synergy.synergy.entity.enums.AuthProvider;
import com.Synergy.synergy.entity.enums.Role;
import com.Synergy.synergy.exception.BadRequestException;
import com.Synergy.synergy.exception.ResourceNotFoundException;
import com.Synergy.synergy.repository.UserRepository;
import com.Synergy.synergy.security.JwtUtils;
import com.Synergy.synergy.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final JwtProperties jwtProperties;

    @Transactional
    public ApiResponse<AuthResponse> signup(RegisterRequest request) {
        try {
            validateSignupRequest(request);

            // Check if user already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email is already in use!");
            }

            // Create user
            User user = User.builder()
                    .email(request.getEmail().toLowerCase().trim())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(Role.USER)
                    .isActive(true)
                    .emailVerified(false)
                    .verificationToken(UUID.randomUUID().toString())
                    .build();

            User savedUser = userRepository.save(user);

            // Generate JWT token and refresh token
            String token = jwtUtils.generateTokenFromEmail(
                    savedUser.getEmail(),
                    savedUser.getId(),
                    savedUser.getRole().name()
            );

            String refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

            AuthResponse response = AuthResponse.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .type(jwtProperties.getType())
                    .expiresIn(jwtProperties.getExpiration())
                    .id(savedUser.getId())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole())
                    .isActive(savedUser.getIsActive())
                    .emailVerified(savedUser.getEmailVerified())
                    .createdAt(savedUser.getCreatedAt())
                    .build();

            return ApiResponse.success("User registered successfully", response, HttpStatus.CREATED.value());

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during user signup: ", e);
            throw new RuntimeException("Registration failed. Please try again.");
        }
    }

    public ApiResponse<AuthResponse> signin(LoginRequest request) {
        try {

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("No user found with email: " + request.getEmail()));

            if (user.getProvider() != AuthProvider.LOCAL) {
                throw new BadCredentialsException("Please sign in using " + user.getProvider().name());
            }
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase().trim(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            // Check if user is active
            if (!userPrincipal.getIsActive()) {
                throw new BadRequestException("Account is deactivated. Please contact support.");
            }

            // Generate JWT token and refresh token
            String jwt = jwtUtils.generateJwtToken(authentication);
            String refreshToken = refreshTokenService.createRefreshToken(userPrincipal.getId());

            AuthResponse response = AuthResponse.builder()
                    .token(jwt)
                    .refreshToken(refreshToken)
                    .id(userPrincipal.getId())
                    .email(userPrincipal.getEmail())
                    .role(userPrincipal.getRole())
                    .isActive(userPrincipal.getIsActive())
                    .emailVerified(true)
                    .createdAt(null)
                    .build();

            return ApiResponse.success("Login successful", response,HttpStatus.OK.value());

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during user signin: ", e);
            throw new BadRequestException("Invalid email or password");
        }
    }

    public ApiResponse<String> forgotPassword(ForgotPasswordRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

            // Generate reset token
            SecureRandom random = new SecureRandom();
            int otp = 100000 + random.nextInt(900000);
            String resetToken = String.valueOf(otp);

            user.setResetToken(resetToken);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // 1 hour expiry

            userRepository.save(user);

            // Send password reset email
            emailService.sendPasswordResetEmail(user.getEmail(), resetToken);

            return ApiResponse.success("Password reset link sent to your email",HttpStatus.OK.value());

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during forgot password: ", e);
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    @Transactional
    public ApiResponse<String> resetPassword(ResetPasswordRequest request) {
        try {
            // Validate passwords match
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                throw new BadRequestException("Passwords do not match");
            }

            // Find user by reset token
            User user = userRepository.findByResetTokenAndNotExpired(request.getToken(), LocalDateTime.now())
                    .orElseThrow(() -> new BadRequestException("Invalid or expired otp"));

            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);

            userRepository.save(user);

            return ApiResponse.success("Password reset successfully",HttpStatus.OK.value());

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during password reset: ", e);
            throw new RuntimeException("Failed to reset password");
        }
    }

    public ApiResponse<String> logout(Long userId) {
        if (userId == null) {
            return ApiResponse.error("User ID cannot be null", HttpStatus.BAD_REQUEST.value());
        }
        try {
            refreshTokenService.revokeRefreshToken(userId);

            return ApiResponse.success("Logout successful", HttpStatus.OK.value());

        } catch (Exception e) {
            log.error("Error during logout: ", e);
            throw new RuntimeException("Logout failed");
        }
    }

    private void validateSignupRequest(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        if (request.getPassword().length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters long");
        }
    }

    @Transactional
    public ApiResponse<String> updatePassword(UpdatePasswordRequest request, UserPrincipal userPrincipal) {

        if (userPrincipal == null) {
            throw new BadRequestException("Unauthorized access");
        }

        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getIsActive()) {
            throw new BadRequestException("Your account is deactivated. Contact support.");
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Old password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }

        if (Objects.equals(request.getOldPassword(), request.getNewPassword())) {
            throw new BadRequestException("New and old passwords should not be same.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return ApiResponse.success("Password updated successfully", HttpStatus.OK.value());
    }

}