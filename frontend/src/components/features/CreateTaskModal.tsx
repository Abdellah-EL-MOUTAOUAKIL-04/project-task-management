import { useForm } from 'react-hook-form';
import { useCreateTask } from '@/hooks';
import { Modal, Button, Input } from '@/components/common';

interface CreateTaskModalProps {
  isOpen: boolean;
  onClose: () => void;
  projectId: number;
}

interface TaskFormData {
  title: string;
  description: string;
  dueDate: string;
}

export const CreateTaskModal = ({ isOpen, onClose, projectId }: CreateTaskModalProps) => {
  const { register, handleSubmit, formState: { errors }, reset } = useForm<TaskFormData>();
  const createTask = useCreateTask(projectId);

  const onSubmit = (data: TaskFormData) => {
    createTask.mutate(
      { ...data, projectId },
      {
        onSuccess: () => {
          reset();
          onClose();
        },
      }
    );
  };

  const handleClose = () => {
    if (!createTask.isPending) {
      reset();
      onClose();
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={handleClose} title="Create New Task">
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Input
          label="Title"
          {...register('title', { required: 'Title is required' })}
          error={errors.title?.message}
          placeholder="Enter task title"
        />

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Description
          </label>
          <textarea
            {...register('description')}
            rows={3}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            placeholder="Enter task description (optional)"
          />
        </div>

        <Input
          label="Due Date"
          type="date"
          {...register('dueDate', { required: 'Due date is required' })}
          error={errors.dueDate?.message}
        />

        {createTask.isError && (
          <div className="text-red-600 text-sm">
            Failed to create task. Please try again.
          </div>
        )}

        <div className="flex gap-3 justify-end pt-4">
          <Button
            type="button"
            onClick={handleClose}
            variant="secondary"
            disabled={createTask.isPending}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="primary"
            isLoading={createTask.isPending}
          >
            Create Task
          </Button>
        </div>
      </form>
    </Modal>
  );
};

