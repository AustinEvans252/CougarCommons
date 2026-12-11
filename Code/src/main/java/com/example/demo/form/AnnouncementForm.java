package com.example.demo.form;
import jakarta.validation.constraints.*;
import com.example.demo.model.Visibility;
/**
 * Captures announcement creation inputs, including the title, message,
 * optional club association, and selected visibility.
 */
public class AnnouncementForm {
    @NotBlank @Size(max=150) private String title;
    @NotBlank @Size(min=10,max=4000) private String message;
    private Long clubId;
    @NotNull private Visibility visibility = Visibility.PUBLIC;
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public Long getClubId(){return clubId;} public void setClubId(Long v){clubId=v;}
    public Visibility getVisibility(){return visibility;} public void setVisibility(Visibility v){visibility=v;}
}
