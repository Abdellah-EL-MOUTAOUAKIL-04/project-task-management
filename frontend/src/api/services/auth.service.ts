import apiClient from '../client';
import type {
  LoginDTO,
  RegisterDTO,
  AuthResponse,
  User,
} from '@/types';

export const authService = {
  login: async (credentials: LoginDTO): Promise<AuthResponse> => {
    const { data } = await apiClient.post<AuthResponse>('/auth/login', credentials);
    return data;
  },

  register: async (userData: RegisterDTO): Promise<User> => {
    const { data } = await apiClient.post<User>('/auth/register', userData);
    return data;
  },

  getProfile: async (): Promise<any> => {
    const { data } = await apiClient.get('/auth/profile');
    return data;
  },
};

