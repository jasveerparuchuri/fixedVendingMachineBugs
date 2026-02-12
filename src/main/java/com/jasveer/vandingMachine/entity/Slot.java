package com.jasveer.vandingMachine.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "slots")
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "current_item_count", nullable = false)
    private Integer currentItemCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "slot",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Item> items;


    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.currentItemCount == null) this.currentItemCount = 0;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // this method is for negative  currentItem count when it goes below 0
    public void decrementItemCount(int amount) {
        int updated = this.currentItemCount - amount;
        this.currentItemCount = Math.max(updated, 0);
    }

}
