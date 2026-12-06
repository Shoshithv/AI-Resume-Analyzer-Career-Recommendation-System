package com.nubt.resumeanalyzer.service;

import com.nubt.resumeanalyzer.dto.Dtos;
import com.nubt.resumeanalyzer.entity.Resume;
import com.nubt.resumeanalyzer.entity.User;
import com.nubt.resumeanalyzer.exception.ApiException;
import com.nubt.resumeanalyzer.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final UserService userService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Transactional
    public Dtos.ResumeDetail upload(String email, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please select a PDF file");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename());
        String displayName = Paths.get(original).getFileName().toString();
        if (!displayName.toLowerCase().endsWith(".pdf")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the uploaded file");
        }
        if (bytes.length < 4 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The file is not a valid PDF");
        }
        String text;
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            text = new PDFTextStripper().getText(doc);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This PDF could not be read");
        }
        if (text == null || text.isBlank()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "No readable text found. Please upload a text-based PDF, not a scanned image");
        }

        User user = userService.findByEmail(email);
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = dir.resolve(UUID.randomUUID() + ".pdf");
        try {
            Files.createDirectories(dir);
            Files.write(target, bytes);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the uploaded file");
        }

        Resume r = new Resume();
        r.setUser(user);
        r.setFileName(displayName);
        r.setFilePath(target.toString());
        r.setExtractedText(text.trim());
        return toDetail(resumeRepository.save(r));
    }

    @Transactional(readOnly = true)
    public List<Dtos.ResumeSummary> list(String email) {
        User user = userService.findByEmail(email);
        return resumeRepository.findByUserOrderByUploadedAtDesc(user).stream()
                .map(r -> new Dtos.ResumeSummary(r.getId(), r.getFileName(), r.getUploadedAt())).toList();
    }

    @Transactional(readOnly = true)
    public Dtos.ResumeDetail get(String email, Long id) {
        return toDetail(findOwned(email, id));
    }

    @Transactional
    public void delete(String email, Long id) {
        Resume r = findOwned(email, id);
        resumeRepository.delete(r);
        try {
            Files.deleteIfExists(Paths.get(r.getFilePath()));
        } catch (IOException ignored) {
            // the database record is already removed; a leftover file is harmless
        }
    }

    private Resume findOwned(String email, Long id) {
        User user = userService.findByEmail(email);
        Resume r = resumeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));
        if (!r.getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Resume not found");
        }
        return r;
    }

    private Dtos.ResumeDetail toDetail(Resume r) {
        return new Dtos.ResumeDetail(r.getId(), r.getFileName(), r.getUploadedAt(), r.getExtractedText());
    }
}
