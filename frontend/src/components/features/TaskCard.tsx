import { Card, Button } from '@/components/common';
import type { Task } from '@/types';

interface TaskCardProps {
  task: Task;
  onToggleComplete: (task: Task) => void;
  onEdit: (task: Task) => void;
  onDelete: (task: Task) => void;
}

export const TaskCard = ({ task, onToggleComplete, onEdit, onDelete }: TaskCardProps) => {
  const isOverdue = !task.isCompleted && new Date(task.dueDate) < new Date();
  const formattedDate = new Date(task.dueDate).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  });

  return (
    <Card className={`transition-all ${task.isCompleted ? 'bg-gray-50 border-green-200' : 'bg-white'}`}>
      <div className="flex items-start gap-4">
        <input
          type="checkbox"
          checked={task.isCompleted}
          onChange={() => onToggleComplete(task)}
          className="mt-1 h-5 w-5 rounded border-gray-300 text-green-600 focus:ring-green-500 cursor-pointer"
        />

        <div className="flex-1 min-w-0">
          <h3 className={`text-lg font-semibold ${task.isCompleted ? 'line-through text-gray-500' : 'text-gray-900'}`}>
            {task.title}
          </h3>
          {task.description && (
            <p className={`mt-1 ${task.isCompleted ? 'text-gray-400' : 'text-gray-600'}`}>
              {task.description}
            </p>
          )}
          <div className="flex items-center gap-4 mt-2 text-sm">
            <span className={`${isOverdue ? 'text-red-600 font-medium' : task.isCompleted ? 'text-gray-400' : 'text-gray-500'}`}>
              Due: {formattedDate}
            </span>
            {isOverdue && !task.isCompleted && (
              <span className="px-2 py-1 bg-red-100 text-red-700 rounded text-xs font-medium">
                Overdue
              </span>
            )}
            {task.isCompleted && (
              <span className="px-2 py-1 bg-green-100 text-green-700 rounded text-xs font-medium">
                ✓ Completed
              </span>
            )}
          </div>
        </div>

        <div className="flex gap-2">
          <Button
            onClick={() => onEdit(task)}
            variant="secondary"
            size="sm"
            disabled={task.isCompleted}
          >
            Edit
          </Button>
          <Button
            onClick={() => onDelete(task)}
            variant="danger"
            size="sm"
          >
            Delete
          </Button>
        </div>
      </div>
    </Card>
  );
};

