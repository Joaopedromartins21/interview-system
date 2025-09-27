// Enums
export enum UserRole {
  CANDIDATE = 'CANDIDATE',
  INTERVIEWER = 'INTERVIEWER',
  ADMIN = 'ADMIN'
}

export enum InterviewStatus {
  SCHEDULED = 'SCHEDULED',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED',
  RESCHEDULED = 'RESCHEDULED'
}

// Interfaces
export interface User {
  id: number;
  name: string;
  email: string;
  role: UserRole;
  createdAt: string;
  active: boolean;
}

export interface Interview {
  id: number;
  title: string;
  description: string;
  candidateId: number;
  interviewerId: number;
  scheduledDate: string;
  status: InterviewStatus;
  feedback?: string;
  score?: number;
  createdAt: string;
  updatedAt: string;
}

// DTOs para criação/atualização
export interface CreateUserDto {
  name: string;
  email: string;
  role: UserRole;
}

export interface UpdateUserDto {
  name: string;
  email: string;
  role: UserRole;
  active: boolean;
}

export interface CreateInterviewDto {
  title: string;
  description: string;
  candidateId: number;
  interviewerId: number;
  scheduledDate: string;
}

export interface UpdateInterviewDto {
  title: string;
  description: string;
  candidateId: number;
  interviewerId: number;
  scheduledDate: string;
  status: InterviewStatus;
}

export interface FeedbackDto {
  feedback: string;
  score: number;
}

// Estatísticas
export interface UserStats {
  total: number;
  candidates: number;
  interviewers: number;
  admins: number;
}

export interface InterviewStats {
  total: number;
  scheduled: number;
  inProgress: number;
  completed: number;
  cancelled: number;
  averageScore: number | null;
}

// Tipos para componentes
export interface ApiResponse<T> {
  data?: T;
  error?: string;
  loading: boolean;
}

export interface TableColumn<T> {
  key: keyof T;
  title: string;
  render?: (value: any, record: T) => React.ReactNode;
}

export interface FormField {
  name: string;
  label: string;
  type: 'text' | 'email' | 'select' | 'textarea' | 'datetime-local' | 'number';
  required?: boolean;
  options?: Array<{ value: string; label: string }>;
  placeholder?: string;
}

