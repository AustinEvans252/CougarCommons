package com.example.demo.service;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommunityModerationService {
    private final AnnouncementRepository announcements;
    private final ModerationActionRepository audit;
    private final ClubService clubs;
    public CommunityModerationService(AnnouncementRepository announcements, ModerationActionRepository audit,
                                      ClubService clubs) {
        this.announcements = announcements; this.audit = audit; this.clubs = clubs;
    }
    @Transactional(readOnly=true)
    public boolean canRemove(Student actor, Announcement post) {
        return actor != null && (actor.isSiteAdmin() || post.getAuthor().getUserId().equals(actor.getUserId())
            || (post.getClub() != null && clubs.canModerate(actor, post.getClub().getClubId())));
    }
    @Transactional
    public Long removePost(Student actor, Long postId, String reason) {
        Announcement post = announcements.findById(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        if (!canRemove(actor, post)) throw new AccessDeniedException("You cannot remove this post.");
        boolean own = post.getAuthor().getUserId().equals(actor.getUserId());
        String sanitized = reason == null ? "" : reason.strip();
        if (!own && (sanitized.isBlank() || sanitized.length() > 240))
            throw new IllegalArgumentException("Moderators must provide a reason (1–240 characters).");
        if (own && sanitized.isBlank()) sanitized = "Author removed their own post";
        if (sanitized.length() > 240) throw new IllegalArgumentException("Reason must be 240 characters or less.");
        audit.save(new ModerationAction(actor, "POST_REMOVED", post.getAuthor().getUserId(),
            post.getClub() == null ? null : post.getClub().getClubId(), postId, sanitized));
        announcements.delete(post);
        return post.getClub() == null ? null : post.getClub().getClubId();
    }
}
