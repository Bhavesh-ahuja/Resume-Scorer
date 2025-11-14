package com.resumescorer.service;

import com.resumescorer.model.Resume;
import com.resumescorer.model.ResumeScore;
import com.resumescorer.repository.ResumeRepository;
import com.resumescorer.repository.ResumeScoreRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ResumeService {
    
    private final ResumeRepository resumeRepository;
    private final ResumeScoreRepository resumeScoreRepository;
    private final ResumeScoringService scoringService;
    
    @Value("${app.upload-dir}")
    private String uploadDir;
    
    public ResumeService(ResumeRepository resumeRepository,
                        ResumeScoreRepository resumeScoreRepository,
                        ResumeScoringService scoringService) {
        this.resumeRepository = resumeRepository;
        this.resumeScoreRepository = resumeScoreRepository;
        this.scoringService = scoringService;
    }
    
    public Resume uploadAndProcessResume(MultipartFile file) throws IOException {
        // Validate file
        validateFile(file);
        
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        String uniqueFileName = UUID.randomUUID().toString() + "." + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFileName);
        
        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Extract text from PDF
        String extractedText = extractTextFromPdf(filePath.toFile());
        
        // Create Resume entity
        Resume resume = new Resume();
        resume.setFileName(uniqueFileName);
        resume.setOriginalFileName(originalFileName);
        resume.setExtractedText(extractedText);
        resume.setFilePath(filePath.toString());
        resume.setFileSize(file.getSize());
        resume.setContentType(file.getContentType());
        
        // Save resume
        resume = resumeRepository.save(resume);
        
        // Calculate and save score
        ResumeScore resumeScore = scoringService.calculateScore(extractedText);
        resumeScore.setResume(resume);
        resumeScoreRepository.save(resumeScore);
        
        // Set the score in resume for response
        resume.setResumeScore(resumeScore);
        
        return resume;
    }
    
    public List<Resume> getAllResumes() {
        return resumeRepository.findAllByOrderByUploadedAtDesc();
    }
    
    public Resume getResumeById(Long id) {
        return resumeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resume not found with id: " + id));
    }
    
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed. Received: " + contentType);
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("File must have .pdf extension");
        }
        
        // Check file size (10MB max)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }
    }
    
    private String extractTextFromPdf(File pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}

