package com.colive.entities;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name="users")
@Getter @Setter @NoArgsConstructor
public class User extends BaseEntity {
    @Column(nullable=false, length=50) private String firstName;
    @Column(nullable=false, length=50) private String lastName;
    @Column(unique=true, nullable=false) private String email;
    // Learning project only: passwords are stored directly, as requested.
    @Column(nullable=false) private String password;
    @Column(length=20) private String phoneNumber;
    private Integer age;
    private String occupation;
    private String foodHabit;
    private String smokingHabit;
    private String sleepingHabit;
    private String cleanliness;
    private boolean status = true;
    public String getFullName() { return firstName + " " + lastName; }
}
