package com.example.demo.form;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.example.demo.model.Visibility;
/**
 * Captures event creation inputs, including title, description, location,
 * start and end times, optional club association, and visibility.
 */
public class ActivityForm {
    @NotBlank @Size(max=140) private String title;
    @NotBlank @Size(min=10,max=2500) private String description;
    @NotBlank @Size(max=150) private String location;
    @NotNull @DateTimeFormat(pattern="yyyy-MM-dd'T'HH:mm") private LocalDateTime startTime;
    @NotNull @DateTimeFormat(pattern="yyyy-MM-dd'T'HH:mm") private LocalDateTime endTime;
    private Long clubId;
    @NotNull private Visibility visibility = Visibility.PUBLIC;
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime v){startTime=v;}
    public LocalDateTime getEndTime(){return endTime;} public void setEndTime(LocalDateTime v){endTime=v;}
    public Long getClubId(){return clubId;} public void setClubId(Long v){clubId=v;}
    public Visibility getVisibility(){return visibility;} public void setVisibility(Visibility v){visibility=v;}
}
