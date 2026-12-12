package com.colive.form;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter
public class AccommodationForm {
    @NotBlank @Size(max=100) private String title;
    @NotBlank @Size(max=100) private String location;
    @NotBlank @Size(max=1000) private String description;
    @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) private BigDecimal monthlyRent;
    @Min(1) @Max(1000) private int totalRooms = 1;
    @Min(0) @Max(1000) private int availableRooms = 1;
    @AssertTrue(message="Available rooms cannot exceed total rooms")
    public boolean isVacancyValid() { return availableRooms <= totalRooms; }
}
