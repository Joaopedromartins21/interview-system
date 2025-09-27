package com.example.interview.model;

/**
 * Enum que define os status possíveis de uma entrevista
 */
public enum InterviewStatus {
    SCHEDULED("Agendada"),
    IN_PROGRESS("Em Andamento"),
    COMPLETED("Concluída"),
    CANCELLED("Cancelada"),
    RESCHEDULED("Reagendada");
    
    private final String description;
    
    InterviewStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return description;
    }
}

