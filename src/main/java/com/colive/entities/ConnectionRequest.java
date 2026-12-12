package com.colive.entities;
import jakarta.persistence.*;
import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor
public class ConnectionRequest extends BaseEntity {
    @Version private Long version;
    public enum Status { PENDING, ACCEPTED, REJECTED }
    @ManyToOne(optional=false) @JoinColumn(nullable=false) private User sender;
    @ManyToOne(optional=false) @JoinColumn(nullable=false) private User receiver;
    // One request per pair, including requests sent in the opposite direction.
    @Column(unique=true, nullable=false) private String pairKey;
    @Enumerated(EnumType.STRING) private Status status = Status.PENDING;
}
