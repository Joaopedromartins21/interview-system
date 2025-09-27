package com.example.interview.model;

/**
 * Enum que define os tipos de usuário no sistema
 */
public enum UserRole {
    CANDIDATE("Candidato"),
    INTERVIEWER("Entrevistador"),
    ADMIN("Administrador");
    
    private final String description;
    
    UserRole(String description) {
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

