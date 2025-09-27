package com.example.interview.config;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

import com.example.interview.resource.UserResource;
import com.example.interview.resource.InterviewResource;
import com.example.interview.filter.CorsFilter;

/**
 * Configuração principal da aplicação JAX-RS
 * Define o path base da API e registra os recursos e filtros
 */
@ApplicationPath("/api")
public class ApplicationConfig extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Registrar recursos (endpoints)
        classes.add(UserResource.class);
        classes.add(InterviewResource.class);
        
        // Registrar filtros
        classes.add(CorsFilter.class);
        
        return classes;
    }
}

