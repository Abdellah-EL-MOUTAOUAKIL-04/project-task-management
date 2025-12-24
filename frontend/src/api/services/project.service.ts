import apiClient from '../client';
import type {
  Project,
  ProjectDetails,
  ProjectProgress,
  CreateProjectDTO,
} from '@/types';

export const projectService = {
  getAll: async (): Promise<Project[]> => {
    const { data } = await apiClient.get<Project[]>('/api/projects');
    return data;
  },

  getById: async (id: number): Promise<ProjectDetails> => {
    const { data } = await apiClient.get<ProjectDetails>(`/api/projects/${id}`);
    return data;
  },

  create: async (project: CreateProjectDTO): Promise<Project> => {
    const { data } = await apiClient.post<Project>('/api/projects', project);
    return data;
  },

  getProgress: async (id: number): Promise<ProjectProgress> => {
    const { data } = await apiClient.get<ProjectProgress>(`/api/projects/${id}/progress`);
    return data;
  },

  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/projects/${id}`);
  },
};

