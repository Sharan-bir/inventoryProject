package com.Synergy.synergy.dto.customer;

import com.Synergy.synergy.entity.enums.Gender;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class CustomerResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private String address;

    private String city;

    private String country;

    private Gender gender;

    private Boolean isActive;

    private LocalDate dob;

    private Long userId;

    private String userEmail;

    private LocalDateTime createdAt;
}