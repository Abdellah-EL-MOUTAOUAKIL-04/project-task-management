import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useUpdateTask } from '@/hooks';
import { Modal, Button, Input } from '@/components/common';
import type { Task } from '@/types';

interface EditTaskModalProps {
  isOpen: boolean;
  onClose: () => void;
  task: Task;
}

interface TaskFormData {
  title: string;
  description: string;
  dueDate: string;
}

export const EditTaskModal = ({ isOpen, onClose, task }: EditTaskModalProps) => {
  const { register, handleSubmit, formState: { errors }, reset } = useForm<TaskFormData>();
  const updateTask = useUpdateTask(task.projectId);

  useEffect(() => {
    if (task) {
      reset({
        title: task.title,
        description: task.description || '',
        dueDate: task.dueDate.split('T')[0],
      });
    }
  }, [task, reset]);

  const onSubmit = (data: TaskFormData) => {
    updateTask.mutate(
      { id: task.id, data },
      {
        onSuccess: () => {
          onClose();
        },
      }
    );
  };

  const handleClose = () => {
    if (!updateTask.isPending) {
      onClose();
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={handleClose} title="Edit Task">
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Input
          label="Title"
          {...register('title', { required: 'Title is required' })}
          error={errors.title?.message}
        />

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Description
          </label>
          <textarea
            {...register('description')}
            rows={3}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          />
        </div>

        <Input
          label="Due Date"
          type="date"
          {...register('dueDate', { required: 'Due date is required' })}
          error={errors.dueDate?.message}
        />

        {updateTask.isError && (
          <div className="text-red-600 text-sm">
            Failed to update task. Please try again.
          </div>
        )}

        <div className="flex gap-3 justify-end pt-4">
          <Button
            type="button"
            onClick={handleClose}
            variant="secondary"
            disabled={updateTask.isPending}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="primary"
            isLoading={updateTask.isPending}
          >
            Update Task
          </Button>
        </div>
      </form>
    </Modal>
  );
};

