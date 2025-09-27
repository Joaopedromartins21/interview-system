package com.example.interview.service;

import com.example.interview.model.User;
import com.example.interview.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para UserService
 */
class UserServiceTest {
    
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService();
    }
    
    @Test
    void testSaveUser() {
        // Arrange
        User user = new User("João Silva", "joao@email.com", UserRole.CANDIDATE);
        
        // Act
        User savedUser = userService.save(user);
        
        // Assert
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals("João Silva", savedUser.getName());
        assertEquals("joao@email.com", savedUser.getEmail());
        assertEquals(UserRole.CANDIDATE, savedUser.getRole());
        assertTrue(savedUser.isActive());
        assertNotNull(savedUser.getCreatedAt());
    }
    
    @Test
    void testFindById() {
        // Arrange
        User user = new User("Maria Santos", "maria@email.com", UserRole.INTERVIEWER);
        User savedUser = userService.save(user);
        
        // Act
        Optional<User> foundUser = userService.findById(savedUser.getId());
        
        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals("Maria Santos", foundUser.get().getName());
    }
    
    @Test
    void testFindByIdNotFound() {
        // Act
        Optional<User> foundUser = userService.findById(999L);
        
        // Assert
        assertFalse(foundUser.isPresent());
    }
    
    @Test
    void testFindByEmail() {
        // Arrange
        User user = new User("Carlos Oliveira", "carlos@empresa.com", UserRole.ADMIN);
        userService.save(user);
        
        // Act
        Optional<User> foundUser = userService.findByEmail("carlos@empresa.com");
        
        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("Carlos Oliveira", foundUser.get().getName());
        assertEquals(UserRole.ADMIN, foundUser.get().getRole());
    }
    
    @Test
    void testFindByEmailNotFound() {
        // Act
        Optional<User> foundUser = userService.findByEmail("naoexiste@email.com");
        
        // Assert
        assertFalse(foundUser.isPresent());
    }
    
    @Test
    void testFindByRole() {
        // Arrange
        User candidate1 = new User("Candidato 1", "cand1@email.com", UserRole.CANDIDATE);
        User candidate2 = new User("Candidato 2", "cand2@email.com", UserRole.CANDIDATE);
        User interviewer = new User("Entrevistador", "ent@email.com", UserRole.INTERVIEWER);
        
        userService.save(candidate1);
        userService.save(candidate2);
        userService.save(interviewer);
        
        // Act
        List<User> candidates = userService.findByRole(UserRole.CANDIDATE);
        List<User> interviewers = userService.findByRole(UserRole.INTERVIEWER);
        
        // Assert
        assertTrue(candidates.size() >= 2); // Pode ter dados de exemplo
        assertTrue(interviewers.size() >= 1);
        
        // Verifica se todos os candidatos retornados têm o role correto
        candidates.forEach(user -> assertEquals(UserRole.CANDIDATE, user.getRole()));
        interviewers.forEach(user -> assertEquals(UserRole.INTERVIEWER, user.getRole()));
    }
    
    @Test
    void testFindActiveUsers() {
        // Arrange
        User activeUser = new User("Ativo", "ativo@email.com", UserRole.CANDIDATE);
        User inactiveUser = new User("Inativo", "inativo@email.com", UserRole.CANDIDATE);
        
        userService.save(activeUser);
        User savedInactive = userService.save(inactiveUser);
        
        // Desativa um usuário
        userService.deactivate(savedInactive.getId());
        
        // Act
        List<User> activeUsers = userService.findActiveUsers();
        
        // Assert
        assertTrue(activeUsers.size() > 0);
        activeUsers.forEach(user -> assertTrue(user.isActive()));
    }
    
    @Test
    void testUpdateUser() {
        // Arrange
        User user = new User("Nome Original", "original@email.com", UserRole.CANDIDATE);
        User savedUser = userService.save(user);
        
        User updatedData = new User("Nome Atualizado", "atualizado@email.com", UserRole.INTERVIEWER);
        
        // Act
        Optional<User> updatedUser = userService.update(savedUser.getId(), updatedData);
        
        // Assert
        assertTrue(updatedUser.isPresent());
        assertEquals(savedUser.getId(), updatedUser.get().getId());
        assertEquals("Nome Atualizado", updatedUser.get().getName());
        assertEquals("atualizado@email.com", updatedUser.get().getEmail());
        assertEquals(UserRole.INTERVIEWER, updatedUser.get().getRole());
        assertEquals(savedUser.getCreatedAt(), updatedUser.get().getCreatedAt()); // Data de criação não muda
    }
    
    @Test
    void testUpdateUserNotFound() {
        // Arrange
        User updatedData = new User("Nome", "email@test.com", UserRole.CANDIDATE);
        
        // Act
        Optional<User> result = userService.update(999L, updatedData);
        
        // Assert
        assertFalse(result.isPresent());
    }
    
    @Test
    void testDeactivateUser() {
        // Arrange
        User user = new User("Teste", "teste@email.com", UserRole.CANDIDATE);
        User savedUser = userService.save(user);
        assertTrue(savedUser.isActive());
        
        // Act
        boolean result = userService.deactivate(savedUser.getId());
        
        // Assert
        assertTrue(result);
        Optional<User> deactivatedUser = userService.findById(savedUser.getId());
        assertTrue(deactivatedUser.isPresent());
        assertFalse(deactivatedUser.get().isActive());
    }
    
    @Test
    void testDeactivateUserNotFound() {
        // Act
        boolean result = userService.deactivate(999L);
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void testDeleteUser() {
        // Arrange
        User user = new User("Para Deletar", "deletar@email.com", UserRole.CANDIDATE);
        User savedUser = userService.save(user);
        
        // Act
        boolean result = userService.delete(savedUser.getId());
        
        // Assert
        assertTrue(result);
        Optional<User> deletedUser = userService.findById(savedUser.getId());
        assertFalse(deletedUser.isPresent());
    }
    
    @Test
    void testDeleteUserNotFound() {
        // Act
        boolean result = userService.delete(999L);
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void testEmailExists() {
        // Arrange
        User user = new User("Teste Email", "teste@existe.com", UserRole.CANDIDATE);
        userService.save(user);
        
        // Act & Assert
        assertTrue(userService.emailExists("teste@existe.com"));
        assertFalse(userService.emailExists("naoexiste@email.com"));
    }
    
    @Test
    void testCount() {
        // Arrange
        long initialCount = userService.count();
        
        User user1 = new User("User 1", "user1@email.com", UserRole.CANDIDATE);
        User user2 = new User("User 2", "user2@email.com", UserRole.INTERVIEWER);
        
        // Act
        userService.save(user1);
        userService.save(user2);
        
        // Assert
        assertEquals(initialCount + 2, userService.count());
    }
    
    @Test
    void testCountByRole() {
        // Arrange
        long initialCandidates = userService.countByRole(UserRole.CANDIDATE);
        long initialInterviewers = userService.countByRole(UserRole.INTERVIEWER);
        
        User candidate = new User("Candidato", "cand@email.com", UserRole.CANDIDATE);
        User interviewer = new User("Entrevistador", "ent@email.com", UserRole.INTERVIEWER);
        
        // Act
        userService.save(candidate);
        userService.save(interviewer);
        
        // Assert
        assertEquals(initialCandidates + 1, userService.countByRole(UserRole.CANDIDATE));
        assertEquals(initialInterviewers + 1, userService.countByRole(UserRole.INTERVIEWER));
    }
}

