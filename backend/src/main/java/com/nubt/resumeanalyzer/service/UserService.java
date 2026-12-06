package com.nubt.resumeanalyzer.service;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.entity.User;
import com.nubt.resumeanalyzer.exception.ApiException;
import com.nubt.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public Dtos.ProfileResponse getProfile(String email) {
        return toResponse(findByEmail(email));
    }

    @Transactional
    public Dtos.ProfileResponse updateProfile(String email, Dtos.ProfileUpdateRequest r) {
        User u = findByEmail(email);
        u.setFullName(r.fullName().trim());
        u.setEducationLevel(r.educationLevel());
        u.setInterests(r.interests());
        u.setPreferredRoles(r.preferredRoles());
        return toResponse(userRepository.save(u));
    }

    public List<Dtos.ProfileResponse> listAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    private Dtos.ProfileResponse toResponse(User u) {
        return new Dtos.ProfileResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(),
                u.getEducationLevel(), u.getInterests(), u.getPreferredRoles());
    }
}
