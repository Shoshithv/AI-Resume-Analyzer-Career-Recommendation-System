package com.nubt.resumeanalyzer.repository;

import com.nubt.resumeanalyzer.entity.JobRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRoleRepository extends JpaRepository<JobRole, Long> {
    boolean existsByTitleIgnoreCase(String title);
}
