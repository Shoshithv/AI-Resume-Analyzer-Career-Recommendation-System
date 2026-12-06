package com.nubt.resumeanalyzer.service;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.entity.JobRole;
import com.nubt.resumeanalyzer.entity.Skill;
import com.nubt.resumeanalyzer.exception.ApiException;
import com.nubt.resumeanalyzer.repository.JobRoleRepository;
import com.nubt.resumeanalyzer.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JobRoleService {
    private final JobRoleRepository jobRoleRepository;
    private final SkillRepository skillRepository;

    @Transactional(readOnly = true)
    public List<Dtos.JobRoleResponse> list() {
        return jobRoleRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Dtos.JobRoleResponse get(Long id) {
        return toResponse(jobRoleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job role not found")));
    }

    @Transactional
    public Dtos.JobRoleResponse create(Dtos.JobRoleRequest r) {
        if (jobRoleRepository.existsByTitleIgnoreCase(r.title().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "A job role with this title already exists");
        }
        JobRole role = new JobRole();
        role.setTitle(r.title().trim());
        role.setDescription(r.description());
        role.setIndustry(r.industry());
        Set<Skill> skills = new HashSet<>();
        for (String name : r.skills()) {
            if (name == null || name.isBlank()) continue;
            String clean = name.trim();
            skills.add(skillRepository.findByNameIgnoreCase(clean).orElseGet(() -> skillRepository.save(new Skill(clean))));
        }
        role.setSkills(skills);
        return toResponse(jobRoleRepository.save(role));
    }

    private Dtos.JobRoleResponse toResponse(JobRole r) {
        List<String> skills = r.getSkills().stream().map(Skill::getName).sorted().toList();
        return new Dtos.JobRoleResponse(r.getId(), r.getTitle(), r.getDescription(), r.getIndustry(), skills);
    }
}
