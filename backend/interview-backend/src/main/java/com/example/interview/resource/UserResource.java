package com.example.interview.resource;

import com.example.interview.model.User;
import com.example.interview.model.UserRole;
import com.example.interview.service.UserService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

/**
 * Recurso REST para operações relacionadas aos usuários
 * Endpoints: /api/users
 */
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {
    
    @Inject
    private UserService userService;
    
    /**
     * Lista todos os usuários
     * GET /api/users
     */
    @GET
    public Response getAllUsers() {
        List<User> users = userService.findAll();
        return Response.ok(users).build();
    }
    
    /**
     * Lista usuários ativos
     * GET /api/users/active
     */
    @GET
    @Path("/active")
    public Response getActiveUsers() {
        List<User> users = userService.findActiveUsers();
        return Response.ok(users).build();
    }
    
    /**
     * Lista usuários por role
     * GET /api/users/role/{role}
     */
    @GET
    @Path("/role/{role}")
    public Response getUsersByRole(@PathParam("role") String roleStr) {
        try {
            UserRole role = UserRole.valueOf(roleStr.toUpperCase());
            List<User> users = userService.findByRole(role);
            return Response.ok(users).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Role inválido: " + roleStr + "\"}")
                    .build();
        }
    }
    
    /**
     * Busca usuário por ID
     * GET /api/users/{id}
     */
    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") Long id) {
        Optional<User> user = userService.findById(id);
        if (user.isPresent()) {
            return Response.ok(user.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Usuário não encontrado\"}")
                .build();
    }
    
    /**
     * Busca usuário por email
     * GET /api/users/email/{email}
     */
    @GET
    @Path("/email/{email}")
    public Response getUserByEmail(@PathParam("email") String email) {
        Optional<User> user = userService.findByEmail(email);
        if (user.isPresent()) {
            return Response.ok(user.get()).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Usuário não encontrado\"}")
                .build();
    }
    
    /**
     * Cria um novo usuário
     * POST /api/users
     */
    @POST
    public Response createUser(User user) {
        // Validações básicas
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Nome é obrigatório\"}")
                    .build();
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Email é obrigatório\"}")
                    .build();
        }
        
        if (user.getRole() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Role é obrigatório\"}")
                    .build();
        }
        
        // Verifica se email já existe
        if (userService.emailExists(user.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Email já está em uso\"}")
                    .build();
        }
        
        User savedUser = userService.save(user);
        return Response.status(Response.Status.CREATED).entity(savedUser).build();
    }
    
    /**
     * Atualiza um usuário existente
     * PUT /api/users/{id}
     */
    @PUT
    @Path("/{id}")
    public Response updateUser(@PathParam("id") Long id, User user) {
        // Validações básicas
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Nome é obrigatório\"}")
                    .build();
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Email é obrigatório\"}")
                    .build();
        }
        
        // Verifica se email já existe para outro usuário
        Optional<User> existingUserWithEmail = userService.findByEmail(user.getEmail());
        if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId().equals(id)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Email já está em uso por outro usuário\"}")
                    .build();
        }
        
        Optional<User> updatedUser = userService.update(id, user);
        if (updatedUser.isPresent()) {
            return Response.ok(updatedUser.get()).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Usuário não encontrado\"}")
                .build();
    }
    
    /**
     * Desativa um usuário
     * DELETE /api/users/{id}/deactivate
     */
    @DELETE
    @Path("/{id}/deactivate")
    public Response deactivateUser(@PathParam("id") Long id) {
        boolean deactivated = userService.deactivate(id);
        if (deactivated) {
            return Response.ok("{\"message\": \"Usuário desativado com sucesso\"}").build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Usuário não encontrado\"}")
                .build();
    }
    
    /**
     * Remove um usuário permanentemente
     * DELETE /api/users/{id}
     */
    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") Long id) {
        boolean deleted = userService.delete(id);
        if (deleted) {
            return Response.ok("{\"message\": \"Usuário removido com sucesso\"}").build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"error\": \"Usuário não encontrado\"}")
                .build();
    }
    
    /**
     * Estatísticas dos usuários
     * GET /api/users/stats
     */
    @GET
    @Path("/stats")
    public Response getUserStats() {
        long totalUsers = userService.count();
        long candidates = userService.countByRole(UserRole.CANDIDATE);
        long interviewers = userService.countByRole(UserRole.INTERVIEWER);
        long admins = userService.countByRole(UserRole.ADMIN);
        
        String stats = String.format(
            "{\"total\": %d, \"candidates\": %d, \"interviewers\": %d, \"admins\": %d}",
            totalUsers, candidates, interviewers, admins
        );
        
        return Response.ok(stats).build();
    }
}

