package com.Synergy.synergy.controller;

import com.Synergy.synergy.dto.ApiResponse;
import com.Synergy.synergy.dto.AuthDTO.*;
import com.Synergy.synergy.security.UserPrincipal;
import com.Synergy.synergy.service.AuthService;
import com.Synergy.synergy.service.RateLimitService;
import com.Synergy.synergy.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Api endpoints for authentication")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final RateLimitService rateLimitService;

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    @PostMapping("/signup")
    @Operation(summary = "Signup user using email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> signup(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {

        String ip = getClientIP(httpRequest);
        if (!rateLimitService.tryConsumeAuth(ip)) {
            System.out.println("Rate limit exceeded for IP: " + ip);
            return ResponseEntity.ok
                    (ApiResponse.error("Too many signup attempts. Please try again later.", HttpStatus.TOO_MANY_REQUESTS.value()));
        }

        ApiResponse<AuthResponse> response = authService.signup(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signin")
    @Operation(summary = "login the user using email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> signin(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ip = getClientIP(httpRequest);
        if (!rateLimitService.tryConsumeAuth(ip)) {
            System.out.println("Rate limit exceeded for IP: " + ip);
            return ResponseEntity.ok
                    (ApiResponse.error("Too many signup attempts. Please try again later.", HttpStatus.TOO_MANY_REQUESTS.value()));
        }
        ApiResponse<AuthResponse> response = authService.signin(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request for forgot password using email")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest httpRequest) {
        String ip = getClientIP(httpRequest);
        if (!rateLimitService.tryConsumeAuth(ip)) {
            return ResponseEntity.ok
                    (ApiResponse.error("Too many signup attempts. Please try again later.", HttpStatus.TOO_MANY_REQUESTS.value()));
        }
        ApiResponse<String> response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Set new password ")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest httpRequest) {
        String ip = getClientIP(httpRequest);
        if (!rateLimitService.tryConsumeAuth(ip)) {
            return ResponseEntity.ok
                    (ApiResponse.error("Too many signup attempts. Please try again later.", HttpStatus.TOO_MANY_REQUESTS.value()));
        }
        ApiResponse<String> response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Request for refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        ApiResponse<AuthResponse> response = refreshTokenService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(summary ="Logout user")
    public ResponseEntity<ApiResponse<String>> logout(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null || userPrincipal.getId() == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated", HttpStatus.UNAUTHORIZED.value()));
        }
        ApiResponse<String> response = authService.logout(userPrincipal.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update-password")
    @Operation(summary = "Update/Change password (Requires Login)")
    public ResponseEntity<ApiResponse<String>> updatePassword(
            @Valid @RequestBody UpdatePasswordRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        ApiResponse<String> response = authService.updatePassword(request, userPrincipal);
        return ResponseEntity.ok(response);
    }
}