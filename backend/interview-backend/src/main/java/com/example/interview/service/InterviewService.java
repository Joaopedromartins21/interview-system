package com.example.interview.service;

import com.example.interview.model.Interview;
import com.example.interview.model.InterviewStatus;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciar operações relacionadas às entrevistas
 * Implementa um repositório em memória para demonstração
 */
@ApplicationScoped
public class InterviewService {
    
    @Inject
    private UserService userService;
    
    private final Map<Long, Interview> interviews = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    public InterviewService() {
        // Dados de exemplo serão criados após a injeção de dependências
    }
    
    /**
     * Inicializa dados de exemplo
     */
    public void initSampleData() {
        if (interviews.isEmpty()) {
            createSampleData();
        }
    }
    
    /**
     * Cria dados de exemplo para demonstração
     */
    private void createSampleData() {
        Interview interview1 = new Interview(
            "Entrevista Técnica - Desenvolvedor Java",
            "Entrevista técnica para vaga de desenvolvedor Java Sênior",
            1L, 3L, LocalDateTime.now().plusDays(2)
        );
        
        Interview interview2 = new Interview(
            "Entrevista RH - Analista de Sistemas",
            "Entrevista comportamental para vaga de analista de sistemas",
            2L, 4L, LocalDateTime.now().plusDays(3)
        );
        
        Interview interview3 = new Interview(
            "Entrevista Final - Tech Lead",
            "Entrevista final com diretoria técnica",
            1L, 5L, LocalDateTime.now().plusDays(5)
        );
        interview3.setStatus(InterviewStatus.COMPLETED);
        interview3.setScore(85);
        interview3.setFeedback("Candidato demonstrou excelente conhecimento técnico e liderança.");
        
        save(interview1);
        save(interview2);
        save(interview3);
    }
    
    /**
     * Salva uma entrevista no sistema
     */
    public Interview save(Interview interview) {
        if (interview.getId() == null) {
            interview.setId(idGenerator.getAndIncrement());
        }
        interviews.put(interview.getId(), interview);
        return interview;
    }
    
    /**
     * Busca uma entrevista por ID
     */
    public Optional<Interview> findById(Long id) {
        return Optional.ofNullable(interviews.get(id));
    }
    
    /**
     * Lista todas as entrevistas
     */
    public List<Interview> findAll() {
        return new ArrayList<>(interviews.values());
    }
    
    /**
     * Lista entrevistas por candidato
     */
    public List<Interview> findByCandidateId(Long candidateId) {
        return interviews.values().stream()
                .filter(interview -> interview.getCandidateId().equals(candidateId))
                .sorted(Comparator.comparing(Interview::getScheduledDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Lista entrevistas por entrevistador
     */
    public List<Interview> findByInterviewerId(Long interviewerId) {
        return interviews.values().stream()
                .filter(interview -> interview.getInterviewerId().equals(interviewerId))
                .sorted(Comparator.comparing(Interview::getScheduledDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Lista entrevistas por status
     */
    public List<Interview> findByStatus(InterviewStatus status) {
        return interviews.values().stream()
                .filter(interview -> interview.getStatus() == status)
                .sorted(Comparator.comparing(Interview::getScheduledDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Lista entrevistas agendadas para hoje
     */
    public List<Interview> findTodayInterviews() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        
        return interviews.values().stream()
                .filter(interview -> interview.getScheduledDate().isAfter(startOfDay) 
                                  && interview.getScheduledDate().isBefore(endOfDay))
                .sorted(Comparator.comparing(Interview::getScheduledDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Lista próximas entrevistas (próximos 7 dias)
     */
    public List<Interview> findUpcomingInterviews() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekFromNow = now.plusDays(7);
        
        return interviews.values().stream()
                .filter(interview -> interview.getScheduledDate().isAfter(now) 
                                  && interview.getScheduledDate().isBefore(weekFromNow))
                .filter(interview -> interview.getStatus() == InterviewStatus.SCHEDULED)
                .sorted(Comparator.comparing(Interview::getScheduledDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Atualiza uma entrevista existente
     */
    public Optional<Interview> update(Long id, Interview updatedInterview) {
        Interview existingInterview = interviews.get(id);
        if (existingInterview != null) {
            updatedInterview.setId(id);
            updatedInterview.setCreatedAt(existingInterview.getCreatedAt());
            updatedInterview.setUpdatedAt(LocalDateTime.now());
            interviews.put(id, updatedInterview);
            return Optional.of(updatedInterview);
        }
        return Optional.empty();
    }
    
    /**
     * Atualiza o status de uma entrevista
     */
    public Optional<Interview> updateStatus(Long id, InterviewStatus status) {
        Interview interview = interviews.get(id);
        if (interview != null) {
            interview.setStatus(status);
            return Optional.of(interview);
        }
        return Optional.empty();
    }
    
    /**
     * Adiciona feedback e score a uma entrevista
     */
    public Optional<Interview> addFeedback(Long id, String feedback, Integer score) {
        Interview interview = interviews.get(id);
        if (interview != null) {
            interview.setFeedback(feedback);
            interview.setScore(score);
            interview.setStatus(InterviewStatus.COMPLETED);
            return Optional.of(interview);
        }
        return Optional.empty();
    }
    
    /**
     * Remove uma entrevista
     */
    public boolean delete(Long id) {
        return interviews.remove(id) != null;
    }
    
    /**
     * Conta total de entrevistas
     */
    public long count() {
        return interviews.size();
    }
    
    /**
     * Conta entrevistas por status
     */
    public long countByStatus(InterviewStatus status) {
        return interviews.values().stream()
                .filter(interview -> interview.getStatus() == status)
                .count();
    }
    
    /**
     * Calcula score médio das entrevistas concluídas
     */
    public OptionalDouble getAverageScore() {
        return interviews.values().stream()
                .filter(interview -> interview.getStatus() == InterviewStatus.COMPLETED)
                .filter(interview -> interview.getScore() != null)
                .mapToInt(Interview::getScore)
                .average();
    }
}

