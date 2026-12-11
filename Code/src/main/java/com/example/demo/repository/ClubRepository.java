package com.example.demo.repository;
import com.example.demo.model.Club;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides Spring Data JPA persistence for campus clubs and retrieves the club
 * directory in alphabetical order.
 */
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findAllByOrderByNameAsc();
}
