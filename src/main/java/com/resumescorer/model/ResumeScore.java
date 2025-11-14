package com.resumescorer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "resume_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumeScore {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false, unique = true)
    private Resume resume;
    
    @Column(nullable = false)
    private Double skillsScore;
    
    @Column(nullable = false)
    private Double experienceScore;
    
    @Column(nullable = false)
    private Double educationScore;
    
    @Column(nullable = false)
    private Double overallScore;
    
    @Column(length = 2000)
    private String skillsAnalysis;
    
    @Column(length = 2000)
    private String experienceAnalysis;
    
    @Column(length = 2000)
    private String educationAnalysis;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime scoredAt;
    
    @PrePersist
    protected void onCreate() {
        scoredAt = LocalDateTime.now();
    }
}

