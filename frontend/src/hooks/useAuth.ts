import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { authService } from '@/api';
import type { LoginDTO, RegisterDTO } from '@/types';

export const useLogin = () => {
  const navigate = useNavigate();

  return useMutation({
    mutationFn: (credentials: LoginDTO) => authService.login(credentials),
    onSuccess: (data) => {
      console.log('Login successful, received data:', data);
      console.log('Token:', data.accessToken);
      console.log('Username:', data.username);

      localStorage.setItem('token', data.accessToken);
      localStorage.setItem('username', data.username);

      console.log('Token stored in localStorage:', localStorage.getItem('token'));

      navigate('/projects');
    },
    onError: (error) => {
      console.error('Login failed:', error);
    }
  });
};

export const useRegister = () => {
  const navigate = useNavigate();

  return useMutation({
    mutationFn: (data: RegisterDTO) => authService.register(data),
    onSuccess: () => {
      navigate('/login');
    },
  });
};

export const useLogout = () => {
  const navigate = useNavigate();

  return () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    navigate('/login');
  };
};

