package com.aquatrack.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "username Required")
    @Size(min = 5, max = 20, message = "Min 5 characters and Max 20 characters")
    private String username;

    @NotBlank(message = "Email Required")
    @Email(message = "Email should be valid like @gmail.com")
    private String email;

    @NotBlank(message = "Password Required")
    @Size(min =8, max = 20, message = "Min 8 characters and Max 20 characters")
    private String password;
}
