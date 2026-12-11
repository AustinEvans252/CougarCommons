package com.example.demo.service;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
/**
 * Manages announcement reporting and review workflows, including duplicate
 * prevention, moderator-scoped report retrieval, dismissal, and resolution
 * when a reported post is removed.
 */
@Service
public class ReportService {
    private final PostReportRepository reports;
    private final AnnouncementRepository posts;
    private final PermissionService permissions;
    private final ClubService clubs;
    private final ModerationActionRepository audit;
    public ReportService(PostReportRepository reports,AnnouncementRepository posts,PermissionService permissions,
                         ClubService clubs,ModerationActionRepository audit){
        this.reports=reports;this.posts=posts;this.permissions=permissions;this.clubs=clubs;this.audit=audit;
    }
    @Transactional
    public void report(Student reporter,Long postId,String reason){
        if (reporter==null)throw new AccessDeniedException("Sign in to report a post.");
        if(reason==null || reason.strip().length()<5 || reason.strip().length()>300)
            throw new IllegalArgumentException("Provide a report reason between 5 and 300 characters.");
        Announcement post=posts.findById(postId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!permissions.canViewAnnouncement(post,reporter))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if(reports.existsByReporter_UserIdAndAnnouncementId(reporter.getUserId(),postId))
            throw new IllegalArgumentException("You already reported this post.");
        reports.save(new PostReport(reporter,post,reason.strip()));
    }
    @Transactional(readOnly=true)
    public List<PostReport> openSiteReports(Student viewer){
        if(viewer==null || !viewer.isSiteAdmin())throw new AccessDeniedException("Site admin required.");
        return reports.findAllByStatusOrderByCreatedAtDesc(PostReport.Status.OPEN);
    }
    @Transactional(readOnly=true)
    public List<PostReport> openClubReports(Student viewer,Long clubId){
        if(!clubs.canManageClub(viewer,clubId))throw new AccessDeniedException("Club manager required.");
        return reports.findAllByClub_ClubIdAndStatusOrderByCreatedAtDesc(clubId,PostReport.Status.OPEN);
    }
    @Transactional
    public void dismiss(Student moderator,Long reportId){
        PostReport report=reports.findById(reportId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(moderator==null || !(moderator.isSiteAdmin() || (report.getClub()!=null &&
            clubs.canManageClub(moderator,report.getClub().getClubId()))))
            throw new AccessDeniedException("You cannot review this report.");
        if(report.getStatus()!=PostReport.Status.OPEN)throw new IllegalArgumentException("Report already reviewed.");
        report.review(moderator,PostReport.Status.DISMISSED);
        audit.save(new ModerationAction(moderator,"POST_REPORT_DISMISSED",report.getReporter().getUserId(),
            report.getClub()==null?null:report.getClub().getClubId(),report.getAnnouncementId(),"Report #"+reportId+" dismissed"));
    }
    @Transactional
    public void markResolvedForPost(Long postId,Student moderator){
        for(PostReport report:reports.findAllByAnnouncementIdAndStatus(postId,PostReport.Status.OPEN)){
            report.review(moderator,PostReport.Status.RESOLVED);
        }
    }
}
