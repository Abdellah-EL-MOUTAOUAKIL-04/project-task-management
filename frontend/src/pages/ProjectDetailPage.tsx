import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useProject, useProjectProgress, useProjectTasks, useToggleTaskComplete, useDeleteTask } from '@/hooks';
import { Layout } from '@/components/layout/Layout';
import { Button, Card, Spinner, ProgressBar } from '@/components/common';
import { TaskList } from '@/components/features/TaskList';
import { CreateTaskModal } from '@/components/features/CreateTaskModal';
import { EditTaskModal } from '@/components/features/EditTaskModal';
import { DeleteConfirmationModal } from '@/components/features/DeleteConfirmationModal';
import type { Task } from '@/types';

export const ProjectDetailPage = () => {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const id = Number(projectId);

  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [editingTask, setEditingTask] = useState<Task | null>(null);
  const [deletingTask, setDeletingTask] = useState<Task | null>(null);

  const { data: project, isLoading: projectLoading } = useProject(id);
  const { data: tasks, isLoading: tasksLoading } = useProjectTasks(id);
  const { data: progressData, isLoading: progressLoading } = useProjectProgress(id);
  const toggleComplete = useToggleTaskComplete(id);
  const deleteTask = useDeleteTask(id);

  const isLoading = projectLoading || tasksLoading || progressLoading;

  if (isLoading) {
    return (
      <Layout>
        <div className="flex justify-center py-12">
          <Spinner size="lg" />
        </div>
      </Layout>
    );
  }

  if (!project) {
    return (
      <Layout>
        <Card>
          <div className="text-center py-12">
            <p className="text-red-600">Project not found</p>
            <Button onClick={() => navigate('/projects')} className="mt-4">
              Back to Projects
            </Button>
          </div>
        </Card>
      </Layout>
    );
  }

  const completedTasks = progressData?.completedTasks || 0;
  const totalTasks = progressData?.totalTasks || 0;
  const progress = progressData?.progressPercentage || 0;

  return (
    <Layout>
      <div className="space-y-6">
        <Button
          onClick={() => navigate('/projects')}
          variant="secondary"
          className="flex items-center gap-2"
        >
          <span>←</span>
          Back
        </Button>

        <Card>
          <div className="space-y-4">
            <div>
              <h1 className="text-3xl font-bold text-gray-900">{project.title}</h1>
              {project.description && (
                <p className="text-gray-600 mt-2">{project.description}</p>
              )}
            </div>

            <div className="space-y-2">
              <div className="flex justify-between text-sm">
                <span className="font-medium text-gray-700">Progress</span>
                <span className="font-semibold text-gray-900">
                  {completedTasks} of {totalTasks} tasks completed ({Math.round(progress)}%)
                </span>
              </div>
              <ProgressBar value={progress} />
            </div>
          </div>
        </Card>

        <div className="flex justify-between items-center">
          <h2 className="text-2xl font-bold text-gray-900">Tasks</h2>
          <Button onClick={() => setIsCreateModalOpen(true)} variant="primary">
            Add Task
          </Button>
        </div>

        {tasks && tasks.length === 0 ? (
          <Card>
            <div className="text-center py-12">
              <p className="text-gray-600 mb-4">No tasks yet</p>
              <Button onClick={() => setIsCreateModalOpen(true)} variant="primary">
                Create your first task
              </Button>
            </div>
          </Card>
        ) : (
          <TaskList
            tasks={tasks || []}
            onToggleComplete={(task) => toggleComplete.mutate(task.id)}
            onEdit={setEditingTask}
            onDelete={setDeletingTask}
          />
        )}
      </div>

      <CreateTaskModal
        isOpen={isCreateModalOpen}
        onClose={() => setIsCreateModalOpen(false)}
        projectId={id}
      />

      {editingTask && (
        <EditTaskModal
          isOpen={true}
          onClose={() => setEditingTask(null)}
          task={editingTask}
        />
      )}

      <DeleteConfirmationModal
        isOpen={!!deletingTask}
        onClose={() => setDeletingTask(null)}
        onConfirm={() => {
          if (deletingTask) {
            deleteTask.mutate(deletingTask.id);
            setDeletingTask(null);
          }
        }}
        title="Delete Task"
        message={`Are you sure you want to delete "${deletingTask?.title}"?`}
        isLoading={deleteTask.isPending}
      />
    </Layout>
  );
};

