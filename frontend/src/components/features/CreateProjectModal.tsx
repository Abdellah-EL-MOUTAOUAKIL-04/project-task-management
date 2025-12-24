import { useForm } from 'react-hook-form';
import { useCreateProject } from '@/hooks';
import { Modal, Button, Input } from '@/components/common';
import type { CreateProjectDTO } from '@/types';

interface CreateProjectModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const CreateProjectModal = ({ isOpen, onClose }: CreateProjectModalProps) => {
  const { register, handleSubmit, formState: { errors }, reset } = useForm<CreateProjectDTO>();
  const createProject = useCreateProject();

  const onSubmit = (data: CreateProjectDTO) => {
    createProject.mutate(data, {
      onSuccess: () => {
        reset();
        onClose();
      },
    });
  };

  const handleClose = () => {
    if (!createProject.isPending) {
      reset();
      onClose();
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={handleClose} title="Create New Project">
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <Input
          label="Title"
          {...register('title', { required: 'Title is required' })}
          error={errors.title?.message}
          placeholder="Enter project title"
        />

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Description
          </label>
          <textarea
            {...register('description')}
            rows={3}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            placeholder="Enter project description (optional)"
          />
        </div>

        {createProject.isError && (
          <div className="text-red-600 text-sm">
            Failed to create project. Please try again.
          </div>
        )}

        <div className="flex gap-3 justify-end pt-4">
          <Button
            type="button"
            onClick={handleClose}
            variant="secondary"
            disabled={createProject.isPending}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="primary"
            isLoading={createProject.isPending}
          >
            Create Project
          </Button>
        </div>
      </form>
    </Modal>
  );
};

