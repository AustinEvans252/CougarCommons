package com.example.demo.model;

import jakarta.persistence.*;
/**
 * Represents a campus club within the CougarCommons application.
 * Encapsulates club information and defines the persistence
 * relationships associated with the club.
 */
@Entity
@Table(name = "clubs")
public class Club {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long clubId;
    @Column(nullable = false, unique = true, length = 120)
    private String name;
    @Column(nullable = false, length = 1800)
    private String description;
    @Column(nullable = false, length = 80)
    private String category;
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    protected Club() { }
    public Club(String name, String description, String category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }
    public Long getClubId() { return clubId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
}
