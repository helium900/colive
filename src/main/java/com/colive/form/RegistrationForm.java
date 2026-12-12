package com.colive.form;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter
public class RegistrationForm {
    @NotBlank @Size(max=50) private String firstName;
    @NotBlank @Size(max=50) private String lastName;
    @NotBlank @Email @Size(max=254) private String email;
    @NotBlank @Size(min=4,max=100) private String password;
}
