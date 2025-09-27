import {
  User,
  Interview,
  CreateUserDto,
  UpdateUserDto,
  CreateInterviewDto,
  UpdateInterviewDto,
  FeedbackDto,
  UserStats,
  InterviewStats,
  UserRole,
  InterviewStatus
} from '@/types';

// Configuração da API
const API_BASE_URL = 'http://localhost:8080/interview-backend/api';

class ApiService {
  private async request<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<T> {
    const url = `${API_BASE_URL}${endpoint}`;
    
    const config: RequestInit = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
      ...options,
    };

    try {
      const response = await fetch(url, config);
      
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`HTTP ${response.status}: ${errorText}`);
      }

      // Se não há conteúdo, retorna null
      if (response.status === 204) {
        return null as T;
      }

      return await response.json();
    } catch (error) {
      console.error(`API Error (${endpoint}):`, error);
      throw error;
    }
  }

  // ===== USUÁRIOS =====
  
  async getUsers(): Promise<User[]> {
    return this.request<User[]>('/users');
  }

  async getActiveUsers(): Promise<User[]> {
    return this.request<User[]>('/users/active');
  }

  async getUsersByRole(role: UserRole): Promise<User[]> {
    return this.request<User[]>(`/users/role/${role}`);
  }

  async getUserById(id: number): Promise<User> {
    return this.request<User>(`/users/${id}`);
  }

  async getUserByEmail(email: string): Promise<User> {
    return this.request<User>(`/users/email/${encodeURIComponent(email)}`);
  }

  async createUser(userData: CreateUserDto): Promise<User> {
    return this.request<User>('/users', {
      method: 'POST',
      body: JSON.stringify(userData),
    });
  }

  async updateUser(id: number, userData: UpdateUserDto): Promise<User> {
    return this.request<User>(`/users/${id}`, {
      method: 'PUT',
      body: JSON.stringify(userData),
    });
  }

  async deactivateUser(id: number): Promise<void> {
    return this.request<void>(`/users/${id}/deactivate`, {
      method: 'DELETE',
    });
  }

  async deleteUser(id: number): Promise<void> {
    return this.request<void>(`/users/${id}`, {
      method: 'DELETE',
    });
  }

  async getUserStats(): Promise<UserStats> {
    return this.request<UserStats>('/users/stats');
  }

  // ===== ENTREVISTAS =====

  async getInterviews(): Promise<Interview[]> {
    return this.request<Interview[]>('/interviews');
  }

  async getInterviewsByStatus(status: InterviewStatus): Promise<Interview[]> {
    return this.request<Interview[]>(`/interviews/status/${status}`);
  }

  async getTodayInterviews(): Promise<Interview[]> {
    return this.request<Interview[]>('/interviews/today');
  }

  async getUpcomingInterviews(): Promise<Interview[]> {
    return this.request<Interview[]>('/interviews/upcoming');
  }

  async getInterviewsByCandidate(candidateId: number): Promise<Interview[]> {
    return this.request<Interview[]>(`/interviews/candidate/${candidateId}`);
  }

  async getInterviewsByInterviewer(interviewerId: number): Promise<Interview[]> {
    return this.request<Interview[]>(`/interviews/interviewer/${interviewerId}`);
  }

  async getInterviewById(id: number): Promise<Interview> {
    return this.request<Interview>(`/interviews/${id}`);
  }

  async createInterview(interviewData: CreateInterviewDto): Promise<Interview> {
    return this.request<Interview>('/interviews', {
      method: 'POST',
      body: JSON.stringify(interviewData),
    });
  }

  async updateInterview(id: number, interviewData: UpdateInterviewDto): Promise<Interview> {
    return this.request<Interview>(`/interviews/${id}`, {
      method: 'PUT',
      body: JSON.stringify(interviewData),
    });
  }

  async updateInterviewStatus(id: number, status: InterviewStatus): Promise<Interview> {
    return this.request<Interview>(`/interviews/${id}/status/${status}`, {
      method: 'PUT',
    });
  }

  async addFeedback(id: number, feedbackData: FeedbackDto): Promise<Interview> {
    return this.request<Interview>(`/interviews/${id}/feedback`, {
      method: 'PUT',
      body: JSON.stringify(feedbackData),
    });
  }

  async deleteInterview(id: number): Promise<void> {
    return this.request<void>(`/interviews/${id}`, {
      method: 'DELETE',
    });
  }

  async getInterviewStats(): Promise<InterviewStats> {
    return this.request<InterviewStats>('/interviews/stats');
  }
}

// Instância singleton do serviço
export const apiService = new ApiService();
export default apiService;

