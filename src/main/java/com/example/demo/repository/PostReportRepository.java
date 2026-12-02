package com.example.demo.repository;
import com.example.demo.model.PostReport;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PostReportRepository extends JpaRepository<PostReport,Long> {
    boolean existsByReporter_UserIdAndAnnouncementId(Long userId,Long announcementId);
    List<PostReport> findAllByStatusOrderByCreatedAtDesc(PostReport.Status status);
    List<PostReport> findAllByClub_ClubIdAndStatusOrderByCreatedAtDesc(Long clubId,PostReport.Status status);
    List<PostReport> findAllByAnnouncementIdAndStatus(Long announcementId,PostReport.Status status);
}
