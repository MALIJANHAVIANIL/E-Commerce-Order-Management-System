package com.example.ordermanagement.dto.response;

import com.example.ordermanagement.entity.Role;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;

    private String email;

    private String firstName;

    private String lastName;

    private String phone;

    private Role role;

    private boolean active;

    private LocalDateTime createdAt;
}
