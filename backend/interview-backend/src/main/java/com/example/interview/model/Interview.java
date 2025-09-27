package com.example.interview.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade Interview representando uma entrevista no sistema
 */
public class Interview {
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("title")
    private String title;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("candidateId")
    private Long candidateId;
    
    @JsonProperty("interviewerId")
    private Long interviewerId;
    
    @JsonProperty("scheduledDate")
    private LocalDateTime scheduledDate;
    
    @JsonProperty("status")
    private InterviewStatus status;
    
    @JsonProperty("feedback")
    private String feedback;
    
    @JsonProperty("score")
    private Integer score;
    
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
    
    // Construtores
    public Interview() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = InterviewStatus.SCHEDULED;
    }
    
    public Interview(String title, String description, Long candidateId, Long interviewerId, LocalDateTime scheduledDate) {
        this();
        this.title = title;
        this.description = description;
        this.candidateId = candidateId;
        this.interviewerId = interviewerId;
        this.scheduledDate = scheduledDate;
    }
    
    // Getters e Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Long getCandidateId() {
        return candidateId;
    }
    
    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }
    
    public Long getInterviewerId() {
        return interviewerId;
    }
    
    public void setInterviewerId(Long interviewerId) {
        this.interviewerId = interviewerId;
    }
    
    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }
    
    public void setScheduledDate(LocalDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }
    
    public InterviewStatus getStatus() {
        return status;
    }
    
    public void setStatus(InterviewStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
        this.updatedAt = LocalDateTime.now();
    }
    
    public Integer getScore() {
        return score;
    }
    
    public void setScore(Integer score) {
        this.score = score;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Interview interview = (Interview) o;
        return Objects.equals(id, interview.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Interview{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", candidateId=" + candidateId +
                ", interviewerId=" + interviewerId +
                ", scheduledDate=" + scheduledDate +
                ", status=" + status +
                ", score=" + score +
                ", createdAt=" + createdAt +
                '}';
    }
}

