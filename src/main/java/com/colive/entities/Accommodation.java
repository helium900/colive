package com.colive.entities;
import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor
public class Accommodation extends BaseEntity {
    @ManyToOne(optional=false) @JoinColumn(nullable=false) private User owner;
    private String title;
    private String location;
    @Column(length=1000) private String description;
    @Column(precision=12, scale=2) private BigDecimal monthlyRent;
    private int totalRooms;
    private int availableRooms;
}
