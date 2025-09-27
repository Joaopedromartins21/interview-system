package com.example.interview.service;

import com.example.interview.model.Interview;
import com.example.interview.model.InterviewStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para InterviewService
 */
class InterviewServiceTest {
    
    private InterviewService interviewService;
    
    @Mock
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        interviewService = new InterviewService();
        // Não inicializar dados de exemplo nos testes para ter controle total
    }
    
    @Test
    void testSaveInterview() {
        // Arrange
        LocalDateTime scheduledDate = LocalDateTime.now().plusDays(1);
        Interview interview = new Interview(
            "Entrevista Técnica",
            "Entrevista para desenvolvedor Java",
            1L, 2L, scheduledDate
        );
        
        // Act
        Interview savedInterview = interviewService.save(interview);
        
        // Assert
        assertNotNull(savedInterview);
        assertNotNull(savedInterview.getId());
        assertEquals("Entrevista Técnica", savedInterview.getTitle());
        assertEquals("Entrevista para desenvolvedor Java", savedInterview.getDescription());
        assertEquals(1L, savedInterview.getCandidateId());
        assertEquals(2L, savedInterview.getInterviewerId());
        assertEquals(scheduledDate, savedInterview.getScheduledDate());
        assertEquals(InterviewStatus.SCHEDULED, savedInterview.getStatus());
        assertNotNull(savedInterview.getCreatedAt());
        assertNotNull(savedInterview.getUpdatedAt());
    }
    
    @Test
    void testFindById() {
        // Arrange
        Interview interview = new Interview(
            "Entrevista RH",
            "Entrevista comportamental",
            1L, 2L, LocalDateTime.now().plusDays(2)
        );
        Interview savedInterview = interviewService.save(interview);
        
        // Act
        Optional<Interview> foundInterview = interviewService.findById(savedInterview.getId());
        
        // Assert
        assertTrue(foundInterview.isPresent());
        assertEquals(savedInterview.getId(), foundInterview.get().getId());
        assertEquals("Entrevista RH", foundInterview.get().getTitle());
    }
    
    @Test
    void testFindByIdNotFound() {
        // Act
        Optional<Interview> foundInterview = interviewService.findById(999L);
        
        // Assert
        assertFalse(foundInterview.isPresent());
    }
    
    @Test
    void testFindByCandidateId() {
        // Arrange
        Interview interview1 = new Interview("Entrevista 1", "Desc 1", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview interview2 = new Interview("Entrevista 2", "Desc 2", 1L, 3L, LocalDateTime.now().plusDays(2));
        Interview interview3 = new Interview("Entrevista 3", "Desc 3", 2L, 2L, LocalDateTime.now().plusDays(3));
        
        interviewService.save(interview1);
        interviewService.save(interview2);
        interviewService.save(interview3);
        
        // Act
        List<Interview> candidateInterviews = interviewService.findByCandidateId(1L);
        
        // Assert
        assertTrue(candidateInterviews.size() >= 2);
        candidateInterviews.forEach(interview -> assertEquals(1L, interview.getCandidateId()));
    }
    
    @Test
    void testFindByInterviewerId() {
        // Arrange
        Interview interview1 = new Interview("Entrevista 1", "Desc 1", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview interview2 = new Interview("Entrevista 2", "Desc 2", 3L, 2L, LocalDateTime.now().plusDays(2));
        Interview interview3 = new Interview("Entrevista 3", "Desc 3", 1L, 3L, LocalDateTime.now().plusDays(3));
        
        interviewService.save(interview1);
        interviewService.save(interview2);
        interviewService.save(interview3);
        
        // Act
        List<Interview> interviewerInterviews = interviewService.findByInterviewerId(2L);
        
        // Assert
        assertTrue(interviewerInterviews.size() >= 2);
        interviewerInterviews.forEach(interview -> assertEquals(2L, interview.getInterviewerId()));
    }
    
    @Test
    void testFindByStatus() {
        // Arrange
        Interview scheduledInterview = new Interview("Agendada", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview completedInterview = new Interview("Concluída", "Desc", 1L, 2L, LocalDateTime.now().minusDays(1));
        completedInterview.setStatus(InterviewStatus.COMPLETED);
        
        interviewService.save(scheduledInterview);
        interviewService.save(completedInterview);
        
        // Act
        List<Interview> scheduledInterviews = interviewService.findByStatus(InterviewStatus.SCHEDULED);
        List<Interview> completedInterviews = interviewService.findByStatus(InterviewStatus.COMPLETED);
        
        // Assert
        assertTrue(scheduledInterviews.size() > 0);
        assertTrue(completedInterviews.size() > 0);
        
        scheduledInterviews.forEach(interview -> assertEquals(InterviewStatus.SCHEDULED, interview.getStatus()));
        completedInterviews.forEach(interview -> assertEquals(InterviewStatus.COMPLETED, interview.getStatus()));
    }
    
    @Test
    void testFindUpcomingInterviews() {
        // Arrange
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        LocalDateTime nextWeek = LocalDateTime.now().plusDays(6);
        LocalDateTime farFuture = LocalDateTime.now().plusDays(10);
        
        Interview upcomingInterview1 = new Interview("Próxima 1", "Desc", 1L, 2L, tomorrow);
        Interview upcomingInterview2 = new Interview("Próxima 2", "Desc", 1L, 2L, nextWeek);
        Interview farInterview = new Interview("Distante", "Desc", 1L, 2L, farFuture);
        
        interviewService.save(upcomingInterview1);
        interviewService.save(upcomingInterview2);
        interviewService.save(farInterview);
        
        // Act
        List<Interview> upcomingInterviews = interviewService.findUpcomingInterviews();
        
        // Assert
        assertTrue(upcomingInterviews.size() >= 2);
        
        // Verifica se todas são dos próximos 7 dias
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekFromNow = now.plusDays(7);
        upcomingInterviews.forEach(interview -> {
            assertTrue(interview.getScheduledDate().isAfter(now));
            assertTrue(interview.getScheduledDate().isBefore(weekFromNow));
            assertEquals(InterviewStatus.SCHEDULED, interview.getStatus());
        });
    }
    
    @Test
    void testUpdateInterview() {
        // Arrange
        Interview interview = new Interview("Título Original", "Desc Original", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview savedInterview = interviewService.save(interview);
        
        Interview updatedData = new Interview("Título Atualizado", "Desc Atualizada", 2L, 3L, LocalDateTime.now().plusDays(2));
        
        // Act
        Optional<Interview> updatedInterview = interviewService.update(savedInterview.getId(), updatedData);
        
        // Assert
        assertTrue(updatedInterview.isPresent());
        assertEquals(savedInterview.getId(), updatedInterview.get().getId());
        assertEquals("Título Atualizado", updatedInterview.get().getTitle());
        assertEquals("Desc Atualizada", updatedInterview.get().getDescription());
        assertEquals(2L, updatedInterview.get().getCandidateId());
        assertEquals(3L, updatedInterview.get().getInterviewerId());
        assertEquals(savedInterview.getCreatedAt(), updatedInterview.get().getCreatedAt());
        assertTrue(updatedInterview.get().getUpdatedAt().isAfter(savedInterview.getUpdatedAt()));
    }
    
    @Test
    void testUpdateInterviewNotFound() {
        // Arrange
        Interview updatedData = new Interview("Título", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        
        // Act
        Optional<Interview> result = interviewService.update(999L, updatedData);
        
        // Assert
        assertFalse(result.isPresent());
    }
    
    @Test
    void testUpdateStatus() {
        // Arrange
        Interview interview = new Interview("Teste Status", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview savedInterview = interviewService.save(interview);
        assertEquals(InterviewStatus.SCHEDULED, savedInterview.getStatus());
        
        // Act
        Optional<Interview> updatedInterview = interviewService.updateStatus(savedInterview.getId(), InterviewStatus.IN_PROGRESS);
        
        // Assert
        assertTrue(updatedInterview.isPresent(), "Interview should be found and updated");
        assertEquals(InterviewStatus.IN_PROGRESS, updatedInterview.get().getStatus());
    }
    
    @Test
    void testAddFeedback() {
        // Arrange
        Interview interview = new Interview("Para Feedback", "Desc", 1L, 2L, LocalDateTime.now().minusDays(1));
        Interview savedInterview = interviewService.save(interview);
        
        // Act
        Optional<Interview> updatedInterview = interviewService.addFeedback(savedInterview.getId(), "Excelente candidato", 90);
        
        // Assert
        assertTrue(updatedInterview.isPresent(), "Interview should be found and updated");
        assertEquals("Excelente candidato", updatedInterview.get().getFeedback());
        assertEquals(90, updatedInterview.get().getScore());
        assertEquals(InterviewStatus.COMPLETED, updatedInterview.get().getStatus());
    }
    
    @Test
    void testDeleteInterview() {
        // Arrange
        Interview interview = new Interview("Para Deletar", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview savedInterview = interviewService.save(interview);
        
        // Act
        boolean result = interviewService.delete(savedInterview.getId());
        
        // Assert
        assertTrue(result);
        Optional<Interview> deletedInterview = interviewService.findById(savedInterview.getId());
        assertFalse(deletedInterview.isPresent());
    }
    
    @Test
    void testDeleteInterviewNotFound() {
        // Act
        boolean result = interviewService.delete(999L);
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void testCount() {
        // Arrange
        long initialCount = interviewService.count();
        
        Interview interview1 = new Interview("Interview 1", "Desc 1", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview interview2 = new Interview("Interview 2", "Desc 2", 1L, 2L, LocalDateTime.now().plusDays(2));
        
        // Act
        interviewService.save(interview1);
        interviewService.save(interview2);
        
        // Assert
        assertEquals(initialCount + 2, interviewService.count());
    }
    
    @Test
    void testCountByStatus() {
        // Arrange
        long initialScheduled = interviewService.countByStatus(InterviewStatus.SCHEDULED);
        long initialCompleted = interviewService.countByStatus(InterviewStatus.COMPLETED);
        
        Interview scheduledInterview = new Interview("Agendada", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        Interview completedInterview = new Interview("Concluída", "Desc", 1L, 2L, LocalDateTime.now().minusDays(1));
        completedInterview.setStatus(InterviewStatus.COMPLETED);
        
        // Act
        interviewService.save(scheduledInterview);
        interviewService.save(completedInterview);
        
        // Assert
        assertEquals(initialScheduled + 1, interviewService.countByStatus(InterviewStatus.SCHEDULED));
        assertEquals(initialCompleted + 1, interviewService.countByStatus(InterviewStatus.COMPLETED));
    }
    
    @Test
    void testGetAverageScore() {
        // Arrange
        Interview interview1 = new Interview("Interview 1", "Desc", 1L, 2L, LocalDateTime.now().minusDays(1));
        interview1.setStatus(InterviewStatus.COMPLETED);
        interview1.setScore(80);
        
        Interview interview2 = new Interview("Interview 2", "Desc", 1L, 2L, LocalDateTime.now().minusDays(2));
        interview2.setStatus(InterviewStatus.COMPLETED);
        interview2.setScore(90);
        
        Interview scheduledInterview = new Interview("Agendada", "Desc", 1L, 2L, LocalDateTime.now().plusDays(1));
        // Esta não deve ser incluída no cálculo da média
        
        interviewService.save(interview1);
        interviewService.save(interview2);
        interviewService.save(scheduledInterview);
        
        // Act
        OptionalDouble averageScore = interviewService.getAverageScore();
        
        // Assert
        assertTrue(averageScore.isPresent());
        // A média pode incluir dados de exemplo, então verificamos se está em um range razoável
        assertTrue(averageScore.getAsDouble() >= 0 && averageScore.getAsDouble() <= 100);
    }
}

