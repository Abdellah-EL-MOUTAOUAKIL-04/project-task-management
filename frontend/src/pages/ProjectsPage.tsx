import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useProjects } from '@/hooks';
import { Layout } from '@/components/layout/Layout';
import { Button, Card, Spinner } from '@/components/common';
import { CreateProjectModal } from '@/components/features/CreateProjectModal';
import { ProjectCard } from '@/components/features/ProjectCard';

export const ProjectsPage = () => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const navigate = useNavigate();

  const { data: projects, isLoading, error } = useProjects();

  const handleProjectClick = (projectId: number) => {
    navigate(`/projects/${projectId}`);
  };

  return (
    <Layout>
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">My Projects</h1>
            <p className="text-gray-600 mt-1">Manage your projects and tasks</p>
          </div>
          <Button onClick={() => setIsModalOpen(true)} variant="primary">
            Create Project
          </Button>
        </div>

        {isLoading && (
          <div className="flex justify-center py-12">
            <Spinner size="lg" />
          </div>
        )}

        {error && (
          <Card>
            <div className="text-center py-12">
              <p className="text-red-600">Failed to load projects. Please try again.</p>
            </div>
          </Card>
        )}

        {!isLoading && !error && projects && projects.length === 0 && (
          <Card>
            <div className="text-center py-12">
              <p className="text-gray-600 mb-4">You don't have any projects yet.</p>
              <Button onClick={() => setIsModalOpen(true)} variant="primary">
                Create Your First Project
              </Button>
            </div>
          </Card>
        )}

        {!isLoading && !error && projects && projects.length > 0 && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {projects.map((project) => (
              <ProjectCard
                key={project.id}
                project={project}
                onClick={() => handleProjectClick(project.id)}
              />
            ))}
          </div>
        )}
      </div>

      <CreateProjectModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
      />
    </Layout>
  );
};

