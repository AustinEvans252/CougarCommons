package com.example.demo.form;
import jakarta.validation.constraints.*;
/**
 * Captures and validates student registration inputs, including name, campus
 * email, student ID, password, and matching password confirmation.
 */
public class RegistrationForm {
    @NotBlank @Size(min=1, max=60) private String firstName;
    @NotBlank @Size(min=1, max=60) private String lastName;
    @NotBlank @Email @Size(max=180) private String email;
    @NotBlank @Pattern(regexp="[0-9]{9}", message="Student ID must be exactly 9 digits (0–9).")
    private String studentId;
    @NotBlank @Size(min=10, max=72)
    @Pattern(regexp="(?s)(?=.*[A-Z])(?=.*[0-9]).{10,72}", message="Password needs 10+ characters, an uppercase letter, and a number.")
    private String password;
    @NotBlank private String confirmPassword;
    @AssertTrue(message="Passwords must match.")
    public boolean isPasswordConfirmationMatching() { return password != null && password.equals(confirmPassword); }
    public String getFirstName(){return firstName;} public void setFirstName(String x){firstName=x;}
    public String getLastName(){return lastName;} public void setLastName(String x){lastName=x;}
    public String getEmail(){return email;} public void setEmail(String x){email=x;}
    public String getStudentId(){return studentId;} public void setStudentId(String x){studentId=x;}
    public String getPassword(){return password;} public void setPassword(String x){password=x;}
    public String getConfirmPassword(){return confirmPassword;} public void setConfirmPassword(String x){confirmPassword=x;}
}
