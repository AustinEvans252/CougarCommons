package com.example.demo.controller;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
/**
 * Handles student submissions of post reports and moderator review requests by
 * delegating report processing to the report service.
 */
@Controller
public class PostReportController {
    private final ReportService reports;
    private final CurrentStudent current;
    public PostReportController(ReportService reports,CurrentStudent current){this.reports=reports;this.current=current;}
    @PostMapping("/posts/{postId}/report")
    public String report(@PathVariable Long postId,@RequestParam String reason){
        try {reports.report(current.require(),postId,reason);return "redirect:/posts?reported";}
        catch(IllegalArgumentException ex){return "redirect:/posts?reportError";}
    }
    @PostMapping("/reports/{reportId}/review")
    public String dismiss(@PathVariable Long reportId,@RequestParam(defaultValue="admin") String returnTo,
                          @RequestParam(required=false) Long clubId){
        try { reports.dismiss(current.require(),reportId); }
        catch(IllegalArgumentException ex) { return "redirect:/" + ("club".equals(returnTo)&&clubId!=null?"clubs/"+clubId+"/manage?reportError":"admin?reportError"); }
        return "redirect:/" + ("club".equals(returnTo)&&clubId!=null?"clubs/"+clubId+"/manage?reportReviewed":"admin?reportReviewed");
    }
}
