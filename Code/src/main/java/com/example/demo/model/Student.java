package com.example.demo.model;
import jakarta.persistence.*;
/**
 * Represents a persisted student account extending the shared user identity
 * model with a student ID, password hash, site-level role, and personal
 * calendar privacy preference.
 */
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

    // Nullable to retain compatibility with existing H2 files; NULL means private.
    @Column(name = "calendar_public")
    private Boolean calendarPublic = false;

    protected Student() { }
    public Student(String studentId, String firstName, String lastName, String email, String passwordHash) {
        this.studentId = studentId;
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        this.passwordHash = passwordHash;
    }
    public boolean isCalendarPublic() { return Boolean.TRUE.equals(calendarPublic); }
    public void setCalendarPublic(boolean value) { this.calendarPublic = value; }
    public String getStudentId() { return studentId; }
    public String getPasswordHash() { return passwordHash; }
    public SiteRole getSiteRole() { return siteRole == null ? SiteRole.STUDENT : siteRole; }
    public void setSiteRole(SiteRole siteRole) { this.siteRole = siteRole; }
    public boolean isSiteAdmin() { return getSiteRole() == SiteRole.SITE_ADMIN; }
    @Override public String getRole() { return getSiteRole().name(); }
}
