import { Card } from '@/components/common';
import type { Project } from '@/types';

interface ProjectCardProps {
  project: Project;
  onClick: () => void;
}

export const ProjectCard = ({ project, onClick }: ProjectCardProps) => {
  return (
    <Card
      className="cursor-pointer hover:shadow-lg transition-shadow"
      onClick={onClick}
    >
      <div className="space-y-3">
        <h3 className="text-xl font-semibold text-gray-900">{project.title}</h3>

        {project.description && (
          <p className="text-gray-600 line-clamp-2">{project.description}</p>
        )}

        <div className="flex items-center justify-between pt-2 border-t border-gray-100">
          <span className="text-sm text-gray-500">
            Owner: {project.ownerUsername}
          </span>
          <span className="text-sm text-blue-600 font-medium">
            View Details →
          </span>
        </div>
      </div>
    </Card>
  );
};

