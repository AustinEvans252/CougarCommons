package com.example.demo.model;

import jakarta.persistence.*;
/**
 * Defines a mapped superclass for user identity and contact information,
 * including the generated user ID, name, unique email, and abstract role
 * contract inherited by student accounts.
 */
@MappedSuperclass
public abstract class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    @Column(nullable = false, length = 60)
    private String firstName;
    @Column(nullable = false, length = 60)
    private String lastName;
    @Column(nullable = false, unique = true, length = 180)
    private String email;

    public Long getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return firstName + " " + lastName; }
    public abstract String getRole();
}
