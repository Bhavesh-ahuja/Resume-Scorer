package com.resumescorer.controller;

import com.resumescorer.model.ApiResponse;
import com.resumescorer.model.Resume;
import com.resumescorer.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@Tag(name = "Resume Management", description = "APIs for managing and scoring resumes")
public class ResumeController {
    
    private final ResumeService resumeService;
    
    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }
    
    @PostMapping("/upload")
    @Operation(summary = "Upload and score a PDF resume", 
               description = "Uploads a PDF resume, extracts text, calculates scores, and stores the data")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Resume uploaded and scored successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid file format or file validation failed"
        )
    })
    public ResponseEntity<ApiResponse<Resume>> uploadResume(
            @Parameter(description = "PDF resume file to upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        try {
            Resume resume = resumeService.uploadAndProcessResume(file);
            return ResponseEntity.ok(ApiResponse.success("Resume uploaded and scored successfully", resume));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Validation error: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Error processing resume: " + e.getMessage()));
        }
    }
    
    @GetMapping
    @Operation(summary = "Get all resumes", 
               description = "Retrieves a list of all uploaded resumes with their scores")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "List of resumes retrieved successfully"
        )
    })
    public ResponseEntity<ApiResponse<List<Resume>>> getAllResumes() {
        List<Resume> resumes = resumeService.getAllResumes();
        return ResponseEntity.ok(ApiResponse.success(resumes));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get resume by ID", 
               description = "Retrieves a specific resume by its ID along with its score")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Resume retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Resume not found"
        )
    })
    public ResponseEntity<ApiResponse<Resume>> getResumeById(
            @Parameter(description = "Resume ID", required = true)
            @PathVariable Long id) {
        
        try {
            Resume resume = resumeService.getResumeById(id);
            return ResponseEntity.ok(ApiResponse.success(resume));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}

