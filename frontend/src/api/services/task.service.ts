import apiClient from '../client';
import type { Task, CreateTaskDTO, UpdateTaskDTO } from '@/types';

// Interface pour la réponse de l'API
interface TaskApiResponse {
  id: number;
  title: string;
  description?: string;
  dueDate: string;
  completed: boolean; // L'API retourne 'completed'
  projectId: number;
}

// Fonction pour transformer la réponse de l'API
const transformTask = (apiTask: TaskApiResponse): Task => ({
  id: apiTask.id,
  title: apiTask.title,
  description: apiTask.description,
  dueDate: apiTask.dueDate,
  isCompleted: apiTask.completed, // Mapper 'completed' à 'isCompleted'
  projectId: apiTask.projectId,
});

export const taskService = {
  getByProject: async (projectId: number): Promise<Task[]> => {
    const { data } = await apiClient.get<TaskApiResponse[]>(`/api/tasks/${projectId}/project`);
    return data.map(transformTask);
  },

  create: async (task: CreateTaskDTO): Promise<Task> => {
    const { data } = await apiClient.post<TaskApiResponse>('/api/tasks', task);
    return transformTask(data);
  },

  update: async (id: number, task: UpdateTaskDTO): Promise<Task> => {
    const { data} = await apiClient.put<TaskApiResponse>(`/api/tasks/${id}`, task);
    return transformTask(data);
  },

  toggleComplete: async (id: number): Promise<Task> => {
    const { data } = await apiClient.patch<TaskApiResponse>(`/api/tasks/${id}/complete`);
    return transformTask(data);
  },

  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/tasks/${id}`);
  },
};

