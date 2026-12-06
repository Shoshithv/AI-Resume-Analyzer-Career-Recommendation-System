package com.nubt.resumeanalyzer.repository;

import com.nubt.resumeanalyzer.entity.Resume;
import com.nubt.resumeanalyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUserOrderByUploadedAtDesc(User user);
}
