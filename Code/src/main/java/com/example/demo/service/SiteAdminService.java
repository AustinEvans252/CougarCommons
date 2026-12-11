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
 * Enforces site administrator access and provides administrative user, post,
 * and audit retrieval, as well as site role changes that protect the last site
 * administrator.
 */
@Service
public class SiteAdminService {
    private final StudentRepository students;
    private final ModerationActionRepository audit;
    private final AnnouncementRepository announcements;
    public SiteAdminService(StudentRepository students, ModerationActionRepository audit,
                            AnnouncementRepository announcements) {
        this.students = students; this.audit = audit; this.announcements = announcements;
    }
    public void requireAdmin(Student actor) {
        if (actor == null || !actor.isSiteAdmin()) throw new AccessDeniedException("Site administrator access required.");
    }
    @Transactional(readOnly=true)
    public List<Student> users(Student actor) {
        requireAdmin(actor);
        return students.findAllByOrderByLastNameAscFirstNameAsc();
    }
    @Transactional(readOnly=true)
    public List<Announcement> allPosts(Student actor) {
        requireAdmin(actor);
        return announcements.findAllByOrderByPublishDateDesc();
    }
    @Transactional(readOnly=true)
    public List<ModerationAction> log(Student actor) {
        requireAdmin(actor);
        return audit.findAllByOrderByOccurredAtDesc();
    }
    @Transactional
    public void changeSiteRole(Student actor, Long userId, SiteRole next) {
        requireAdmin(actor);
        if (next == null) throw new IllegalArgumentException("Choose a site role.");
        Student target = students.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        SiteRole old = target.getSiteRole();
        if (old == next) return;
        if (old == SiteRole.SITE_ADMIN && next == SiteRole.STUDENT
            && students.countBySiteRole(SiteRole.SITE_ADMIN) <= 1) {
            throw new IllegalArgumentException("The last site administrator cannot be removed.");
        }
        target.setSiteRole(next);
        students.save(target);
        audit.save(new ModerationAction(actor, "SITE_ROLE_CHANGED", userId, null, null,
            "Site role changed from " + old + " to " + next));
    }
}
