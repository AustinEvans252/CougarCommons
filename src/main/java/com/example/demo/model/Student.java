package com.example.demo.model;
import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student extends User {
    @Column(nullable = false, unique = true, length = 20)
    private String studentId;
    @Column(nullable = false, length = 100)
    private String passwordHash;
    // Nullable for compatibility with databases created by the previous starter.
    // Older students with no value are treated as STUDENT.
    @Enumerated(EnumType.STRING)
    @Column(name = "site_role", length = 24)
    private SiteRole siteRole = SiteRole.STUDENT;

    protected Student() { }
    public Student(String studentId, String firstName, String lastName, String email, String passwordHash) {
        this.studentId = studentId;
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        this.passwordHash = passwordHash;
    }
    public String getStudentId() { return studentId; }
    public String getPasswordHash() { return passwordHash; }
    public SiteRole getSiteRole() { return siteRole == null ? SiteRole.STUDENT : siteRole; }
    public void setSiteRole(SiteRole siteRole) { this.siteRole = siteRole; }
    public boolean isSiteAdmin() { return getSiteRole() == SiteRole.SITE_ADMIN; }
    @Override public String getRole() { return getSiteRole().name(); }
}
