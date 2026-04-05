package com.resumebuilder.repository;

import com.resumebuilder.entity.Share;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShareRepository extends JpaRepository<Share, Long> {
    Optional<Share> findByToken(String token);
    Optional<Share> findByResumeId(Long resumeId);
}
