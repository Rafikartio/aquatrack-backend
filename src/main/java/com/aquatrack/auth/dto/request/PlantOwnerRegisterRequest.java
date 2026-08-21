package com.aquatrack.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class PlantOwnerRegisterRequest {

    @NotBlank(message = "username Required")
    @Size(min = 5, max = 20, message = "Min 5 characters and Max 20 characters")
    private String username;

    @NotBlank(message = "Email Required")
    @Email(message = "Email should be valid like @gmail.com")
    private String email;

    @NotBlank(message = "Password Required")
    @Size(min =8, max = 20, message = "Min 8 characters and Max 20 characters")
    private String password;

    @NotBlank(message = "Phone No Required")
    @Size(min = 11, max = 11, message = "Number should be valid pakistani")
    private String phone;
}
