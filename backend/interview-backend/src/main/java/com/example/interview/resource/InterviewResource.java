package com.example.interview.resource;

import com.example.interview.model.Interview;
import com.example.interview.model.InterviewStatus;
import com.example.interview.service.InterviewService;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Recurso REST para operações relacionadas às entrevistas
 * Endpoints: /api/interviews
 */
@Path("/interviews")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InterviewResource {
    
    @Inject
    private InterviewService interviewService;
    
    @PostConstruct
    public void init() {
        // Inicializa dados de exemplo após injeção de dependências
        interviewService.initSampleData();
    }
    
    /**
     * Lista todas as entrevistas
     * GET /api/interviews
     */
    @GET
    public Response getAllInterviews() {
        List<Interview> interviews = interviewService.findAll();
        return Response.ok(interviews).build();
    }
    
    /**
     * Lista entrevistas por status
     * GET /api/interviews/status/{status}
     */
    @GET
    @Path("/status/{status}")
    public Response getInterviewsByStatus(@PathParam("status") String statusStr) {
        try {
            InterviewStatus status = InterviewStatus.valueOf(statusStr.toUpperCase());
            List<Interview> interviews = interviewService.findByStatus(status);
            return Response.ok(interviews).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Status inválido: " + statusStr + "\"}")
                    .build();
        }
    }
    
    /**
     * Lista entrevistas de hoje
     * GET /api/interviews/today
     */
    @GET
    @Path("/today")
    public Response getTodayInterviews() {
        List<Interview> interviews = interviewService.findTodayInterviews();
        return Response.ok(interviews).build();
    }
    
    /**
     * Lista próximas entrevistas (próximos 7 dias)
     * GET /api/interviews/upcoming
     */
    @GET
    @Path("/upcoming")
    public Response getUpcomingInterviews() {
        List<Interview> interviews = interviewService.findUpcomingInterviews();
        return Response.ok(interviews).build();
    }
    
    /**
     * Lista entrevistas por candidato
     * GET /api/interviews/candidate/{candidateId}
     */
    @GET
    @Path("/candidate/{candidateId}")
    public Response getInterviewsByCandidate(@PathParam("candidateId") Long candidateId) {
        List<Interview> interviews = interviewService.findByCandidateId(candidateId);
        return Response.ok(interviews).build();
    }
    
    /**
     * Lista entrevistas por entrevistador
     * GET /api/interviews/interviewer/{interviewerId}
     */
    @GET
    @Path("/interviewer/{interviewerId}")
    public Response getInterviewsByInterviewer(@PathParam("interviewerId") Long interviewerId) {
        List<Interview> interviews = interviewService.findByInterviewerId(interviewerId);
        return Response.ok(interviews).build();
    }
    
    /**
     * Busca entrevista por ID
     * GET /api/interviews/{id}
     */
    @GET
    @Path("/{id}")
    public Response getInterviewById(@PathParam("id") Long id) {
        Optional<Interview> interview = interviewService.findById(id);
        if (interview.isPresent()) {
            return Response.ok(interview.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Entrevista não encontrada\"}")
                .build();
    }
    
    /**
     * Cria uma nova entrevista
     * POST /api/interviews
     */
    @POST
    public Response createInterview(Interview interview) {
        // Validações básicas
        if (interview.getTitle() == null || interview.getTitle().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Título é obrigatório\"}")
                    .build();
        }
        
        if (interview.getCandidateId() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"ID do candidato é obrigatório\"}")
                    .build();
        }
        
        if (interview.getInterviewerId() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"ID do entrevistador é obrigatório\"}")
                    .build();
        }
        
        if (interview.getScheduledDate() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Data agendada é obrigatória\"}")
                    .build();
        }
        
        Interview savedInterview = interviewService.save(interview);
        return Response.status(Response.Status.CREATED).entity(savedInterview).build();
    }
    
    /**
     * Atualiza uma entrevista existente
     * PUT /api/interviews/{id}
     */
    @PUT
    @Path("/{id}")
    public Response updateInterview(@PathParam("id") Long id, Interview interview) {
        // Validações básicas
        if (interview.getTitle() == null || interview.getTitle().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Título é obrigatório\"}")
                    .build();
        }
        
        Optional<Interview> updatedInterview = interviewService.update(id, interview);
        if (updatedInterview.isPresent()) {
            return Response.ok(updatedInterview.get()).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Entrevista não encontrada\"}")
                .build();
    }
    
    /**
     * Atualiza o status de uma entrevista
     * PUT /api/interviews/{id}/status/{status}
     */
    @PUT
    @Path("/{id}/status/{status}")
    public Response updateInterviewStatus(@PathParam("id") Long id, @PathParam("status") String statusStr) {
        try {
            InterviewStatus status = InterviewStatus.valueOf(statusStr.toUpperCase());
            Optional<Interview> updatedInterview = interviewService.updateStatus(id, status);
            
            if (updatedInterview.isPresent()) {
                return Response.ok(updatedInterview.get()).build();
            }
            
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Entrevista não encontrada\"}")
                    .build();
                    
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Status inválido: " + statusStr + "\"}")
                    .build();
        }
    }
    
    /**
     * Adiciona feedback e score a uma entrevista
     * PUT /api/interviews/{id}/feedback
     */
    @PUT
    @Path("/{id}/feedback")
    public Response addFeedback(@PathParam("id") Long id, FeedbackRequest request) {
        if (request.feedback == null || request.feedback.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Feedback é obrigatório\"}")
                    .build();
        }
        
        if (request.score == null || request.score < 0 || request.score > 100) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Score deve estar entre 0 e 100\"}")
                    .build();
        }
        
        Optional<Interview> updatedInterview = interviewService.addFeedback(id, request.feedback, request.score);
        
        if (updatedInterview.isPresent()) {
            return Response.ok(updatedInterview.get()).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Entrevista não encontrada\"}")
                .build();
    }
    
    /**
     * Remove uma entrevista
     * DELETE /api/interviews/{id}
     */
    @DELETE
    @Path("/{id}")
    public Response deleteInterview(@PathParam("id") Long id) {
        boolean deleted = interviewService.delete(id);
        if (deleted) {
            return Response.ok("{\"message\": \"Entrevista removida com sucesso\"}").build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Entrevista não encontrada\"}")
                .build();
    }
    
    /**
     * Estatísticas das entrevistas
     * GET /api/interviews/stats
     */
    @GET
    @Path("/stats")
    public Response getInterviewStats() {
        long totalInterviews = interviewService.count();
        long scheduled = interviewService.countByStatus(InterviewStatus.SCHEDULED);
        long inProgress = interviewService.countByStatus(InterviewStatus.IN_PROGRESS);
        long completed = interviewService.countByStatus(InterviewStatus.COMPLETED);
        long cancelled = interviewService.countByStatus(InterviewStatus.CANCELLED);
        
        OptionalDouble averageScore = interviewService.getAverageScore();
        String avgScoreStr = averageScore.isPresent() ? 
            String.format("%.1f", averageScore.getAsDouble()) : "null";
        
        String stats = String.format(
            "{\"total\": %d, \"scheduled\": %d, \"inProgress\": %d, \"completed\": %d, \"cancelled\": %d, \"averageScore\": %s}",
            totalInterviews, scheduled, inProgress, completed, cancelled, avgScoreStr
        );
        
        return Response.ok(stats).build();
    }
    
    /**
     * Classe auxiliar para receber dados de feedback
     */
    public static class FeedbackRequest {
        public String feedback;
        public Integer score;
    }
}

