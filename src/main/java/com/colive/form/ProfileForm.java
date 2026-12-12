package com.colive.form;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter
public class ProfileForm {
    @NotBlank @Size(max=50) private String firstName;
    @NotBlank @Size(max=50) private String lastName;
    @NotNull @Min(18) @Max(120) private Integer age;
    @NotBlank @Size(max=100) private String occupation;
    @NotBlank @Pattern(regexp="[0-9+() -]{7,20}", message="Enter a valid contact number") private String phoneNumber;
    @NotBlank @Pattern(regexp="VEGETARIAN|NON_VEGETARIAN|VEGAN") private String foodHabit;
    @NotBlank @Pattern(regexp="NON_SMOKER|SMOKER") private String smokingHabit;
    @NotBlank @Pattern(regexp="EARLY_BIRD|NIGHT_OWL") private String sleepingHabit;
    @NotBlank @Pattern(regexp="VERY_TIDY|MODERATE|RELAXED") private String cleanliness;
}
