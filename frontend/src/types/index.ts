export interface User {
  id: number;
  username: string;
}

export interface LoginDTO {
  username: string;
  password: string;
}

export interface LoginCredentials {
  username: string;
  password: string;
}

export interface RegisterDTO {
  username: string;
  password: string;
  roles?: string[];
}

export interface RegisterData {
  username: string;
  password: string;
  roles?: string[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType?: string;
  username: string;
}

export interface Project {
  id: number;
  title: string;
  description?: string;
  ownerUsername: string;
}

export interface ProjectDetails extends Project {
  tasks: Task[];
}

export interface ProjectProgress {
  totalTasks: number;
  completedTasks: number;
  progressPercentage: number;
}

export interface Task {
  id: number;
  title: string;
  description?: string;
  dueDate: string;
  isCompleted: boolean;
  projectId: number;
}

export interface CreateProjectDTO {
  title: string;
  description?: string;
}

export interface CreateTaskDTO {
  title: string;
  description?: string;
  dueDate: string;
  projectId: number;
}

export interface UpdateTaskDTO {
  title: string;
  description?: string;
  dueDate: string;
}

export interface ErrorResponse {
  status: number;
  message: string;
  timestamp: string;
}

