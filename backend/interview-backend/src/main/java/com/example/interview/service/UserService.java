package com.example.interview.service;

import com.example.interview.model.User;
import com.example.interview.model.UserRole;
import javax.enterprise.context.ApplicationScoped;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciar operações relacionadas aos usuários
 * Implementa um repositório em memória para demonstração
 */
@ApplicationScoped
public class UserService {
    
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    public UserService() {
        // Dados de exemplo
        createSampleData();
    }
    
    /**
     * Cria dados de exemplo para demonstração
     */
    private void createSampleData() {
        User candidate1 = new User("João Silva", "joao.silva@email.com", UserRole.CANDIDATE);
        User candidate2 = new User("Maria Santos", "maria.santos@email.com", UserRole.CANDIDATE);
        User interviewer1 = new User("Carlos Oliveira", "carlos.oliveira@empresa.com", UserRole.INTERVIEWER);
        User interviewer2 = new User("Ana Costa", "ana.costa@empresa.com", UserRole.INTERVIEWER);
        User admin = new User("Admin Sistema", "admin@sistema.com", UserRole.ADMIN);
        
        save(candidate1);
        save(candidate2);
        save(interviewer1);
        save(interviewer2);
        save(admin);
    }
    
    /**
     * Salva um usuário no sistema
     */
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.getAndIncrement());
        }
        users.put(user.getId(), user);
        return user;
    }
    
    /**
     * Busca um usuário por ID
     */
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }
    
    /**
     * Busca um usuário por email
     */
    public Optional<User> findByEmail(String email) {
        return users.values().stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
    
    /**
     * Lista todos os usuários
     */
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }
    
    /**
     * Lista usuários por role
     */
    public List<User> findByRole(UserRole role) {
        return users.values().stream()
                .filter(user -> user.getRole() == role)
                .collect(Collectors.toList());
    }
    
    /**
     * Lista apenas usuários ativos
     */
    public List<User> findActiveUsers() {
        return users.values().stream()
                .filter(User::isActive)
                .collect(Collectors.toList());
    }
    
    /**
     * Atualiza um usuário existente
     */
    public Optional<User> update(Long id, User updatedUser) {
        User existingUser = users.get(id);
        if (existingUser != null) {
            updatedUser.setId(id);
            updatedUser.setCreatedAt(existingUser.getCreatedAt());
            users.put(id, updatedUser);
            return Optional.of(updatedUser);
        }
        return Optional.empty();
    }
    
    /**
     * Desativa um usuário (soft delete)
     */
    public boolean deactivate(Long id) {
        User user = users.get(id);
        if (user != null) {
            user.setActive(false);
            return true;
        }
        return false;
    }
    
    /**
     * Remove um usuário permanentemente
     */
    public boolean delete(Long id) {
        return users.remove(id) != null;
    }
    
    /**
     * Verifica se um email já está em uso
     */
    public boolean emailExists(String email) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }
    
    /**
     * Conta total de usuários
     */
    public long count() {
        return users.size();
    }
    
    /**
     * Conta usuários por role
     */
    public long countByRole(UserRole role) {
        return users.values().stream()
                .filter(user -> user.getRole() == role)
                .count();
    }
}

