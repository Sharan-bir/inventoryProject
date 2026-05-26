package com.Synergy.synergy.dto.AuthDTO;

import com.Synergy.synergy.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String refreshToken;
    private String type;
    private Long expiresIn;
    private Long id;
    private String email;
    private Role role;
    private Boolean isActive;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
}
