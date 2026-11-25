package com.example.demo.form;
import jakarta.validation.constraints.*;

public class RegistrationForm {
    @NotBlank @Size(min=1, max=60) private String firstName;
    @NotBlank @Size(min=1, max=60) private String lastName;
    @NotBlank @Email @Size(max=180) private String email;
    @NotBlank @Pattern(regexp="[0-9]{5,12}", message="Enter a numeric student ID (5–12 digits).")
    private String studentId;
    @NotBlank @Size(min=10, max=72, message="Use at least 10 characters for your password.")
    private String password;
    public String getFirstName(){return firstName;} public void setFirstName(String x){firstName=x;}
    public String getLastName(){return lastName;} public void setLastName(String x){lastName=x;}
    public String getEmail(){return email;} public void setEmail(String x){email=x;}
    public String getStudentId(){return studentId;} public void setStudentId(String x){studentId=x;}
    public String getPassword(){return password;} public void setPassword(String x){password=x;}
}
