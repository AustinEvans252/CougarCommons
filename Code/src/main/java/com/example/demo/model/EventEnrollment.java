package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a unique association between a student and an activity saved to
 * that student's personal calendar, including the time it was added.
 */
@Entity
@Table(name="event_enrollments", uniqueConstraints=@UniqueConstraint(columnNames={"student_user_id","activity_id"}))
public class EventEnrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long enrollmentId;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="student_user_id",nullable=false) private Student student;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="activity_id",nullable=false) private Activity activity;
    @Column(nullable=false) private LocalDateTime addedAt;
    protected EventEnrollment() {}
    public EventEnrollment(Student student, Activity activity) { this.student=student;this.activity=activity;this.addedAt=LocalDateTime.now(); }
    public Long getEnrollmentId(){return enrollmentId;}
    public Student getStudent(){return student;}
    public Activity getActivity(){return activity;}
    public LocalDateTime getAddedAt(){return addedAt;}
}
