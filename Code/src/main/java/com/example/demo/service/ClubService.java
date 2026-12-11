package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
/**
 * Manages club directory access, membership and roster operations, club-
 * specific roles, management permissions, leadership transfers, and audited
 * member administration.
 */
@Service
public class ClubService {
    private final ClubRepository clubs;
    private final GroupParticipantRepository participants;
    private final ModerationActionRepository audit;
    public ClubService(ClubRepository clubs, GroupParticipantRepository participants,
                       ModerationActionRepository audit) {
        this.clubs = clubs; this.participants = participants; this.audit = audit;
    }
    @Transactional(readOnly=true)
    public List<Club> getClubs() { return clubs.findAllByOrderByNameAsc(); }
    @Transactional(readOnly=true)
    public Club getClub(Long clubId) {
        return clubs.findById(clubId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Club not found"));
    }
    @Transactional(readOnly=true)
    public boolean isMember(Student student, Long clubId) {
        return student != null && participants.existsByStudent_UserIdAndClub_ClubId(student.getUserId(), clubId);
    }
    @Transactional(readOnly=true)
    public ClubRole getRole(Student student, Long clubId) {
        if (student == null) return null;
        return participants.findByStudent_UserIdAndClub_ClubId(student.getUserId(), clubId)
            .map(GroupParticipant::getClubRole).orElse(null);
    }
    @Transactional(readOnly=true)
    public boolean isLeaderOfAnyClub(Student student) {
        return student != null && participants.findAllByStudent_UserId(student.getUserId()).stream()
            .anyMatch(GroupParticipant::isLeader);
    }
    @Transactional(readOnly=true)
    public boolean canSeeRoster(Student student, Long clubId) {
        return student != null && (student.isSiteAdmin() || isMember(student, clubId));
    }
    @Transactional(readOnly=true)
    public boolean canModerate(Student student, Long clubId) {
        if (student == null) return false;
        if (student.isSiteAdmin()) return true;
        ClubRole role = getRole(student, clubId);
        return role == ClubRole.LEADER || role == ClubRole.ADMIN;
    }
    @Transactional(readOnly=true)
    public boolean canManageRoles(Student student, Long clubId) {
        return student != null && (student.isSiteAdmin() || getRole(student, clubId) == ClubRole.LEADER);
    }
    @Transactional(readOnly=true)
    public List<GroupParticipant> getMembersForViewer(Long clubId, Student viewer) {
        getClub(clubId);
        if (!canSeeRoster(viewer, clubId)) return List.of();
        return participants.findAllByClub_ClubIdOrderByJoinedAtAsc(clubId);
    }
    /** Club admin/leader only. Site admins have their own global admin page. */
    @Transactional(readOnly=true)
    public boolean canManageClub(Student student, Long clubId) {
        if (student == null) return false;
        ClubRole role = getRole(student,clubId);
        return role == ClubRole.ADMIN || role == ClubRole.LEADER;
    }
    @Transactional(readOnly=true)
    public List<Club> getManagedClubs(Student student) {
        if (student == null) return List.of();
        return participants.findAllByStudent_UserId(student.getUserId()).stream()
            .filter(m -> m.isClubAdmin()).map(GroupParticipant::getClub).toList();
    }
    /** Managers may remove members; only a leader may remove another admin. Never remove a leader this way. */
    @Transactional
    public void removeMember(Student actor, Long clubId, Long targetUserId) {
        if (!canManageClub(actor,clubId) && (actor==null || !actor.isSiteAdmin()))
            throw new AccessDeniedException("You cannot manage this club's members.");
        GroupParticipant target = participants.findByStudent_UserIdAndClub_ClubId(targetUserId, clubId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Member not found"));
        if (target.getClubRole() == ClubRole.LEADER)
            throw new IllegalArgumentException("Transfer leadership before removing a leader.");
        if (target.getClubRole() == ClubRole.ADMIN && !actor.isSiteAdmin() && getRole(actor,clubId) != ClubRole.LEADER)
            throw new AccessDeniedException("Only the leader can remove another club admin.");
        if (target.getStudent().getUserId().equals(actor.getUserId()))
            throw new IllegalArgumentException("Use Leave club to remove your own membership.");
        participants.delete(target);
        audit.save(new ModerationAction(actor, "CLUB_MEMBER_REMOVED", targetUserId, clubId, null,
            "Club membership removed by manager"));
    }

    @Transactional(readOnly=true)
    public List<Club> getEnrolledClubs(Student student) {
        if (student == null) return List.of();
        return participants.findAllByStudent_UserId(student.getUserId()).stream().map(GroupParticipant::getClub).toList();
    }
    @Transactional(readOnly=true)
    public long countMembers(Long clubId) { return participants.countByClub_ClubId(clubId); }
    @Transactional
    public void addMembership(Club club, Student student) {
        if (!isMember(student, club.getClubId())) participants.save(new GroupParticipant(student, club));
    }
    @Transactional
    public void removeMembership(Club club, Student student) {
        participants.findByStudent_UserIdAndClub_ClubId(student.getUserId(), club.getClubId())
            .ifPresent(m -> {
                if (m.isLeader()) throw new IllegalArgumentException("Transfer club leadership before leaving the club.");
                participants.delete(m);
            });
    }
    @Transactional
    public void changeClubRole(Student actor, Long clubId, Long targetUserId, ClubRole next) {
        if (!canManageRoles(actor, clubId)) throw new AccessDeniedException("Only club leaders or site admins can change club roles.");
        if (next == null) throw new IllegalArgumentException("Choose a club role.");
        GroupParticipant target = participants.findByStudent_UserIdAndClub_ClubId(targetUserId, clubId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
        ClubRole old = target.getClubRole();
        if (old == next) return;
        if (!actor.isSiteAdmin() && old == ClubRole.LEADER && next != ClubRole.LEADER)
            throw new IllegalArgumentException("To hand off leadership, promote the next leader instead.");
        if (next == ClubRole.LEADER) {
            // A club has at most one leader: promoting someone automatically hands off the current role.
            for (GroupParticipant member : participants.findAllByClub_ClubIdOrderByJoinedAtAsc(clubId)) {
                if (member.isLeader() && !member.getMembershipId().equals(target.getMembershipId())) {
                    member.setClubRole(ClubRole.ADMIN);
                    participants.save(member);
                }
            }
        }
        target.setClubRole(next);
        participants.save(target);
        audit.save(new ModerationAction(actor, "CLUB_ROLE_CHANGED", targetUserId, clubId, null,
            "Club role changed from " + old + " to " + next));
    }
}
