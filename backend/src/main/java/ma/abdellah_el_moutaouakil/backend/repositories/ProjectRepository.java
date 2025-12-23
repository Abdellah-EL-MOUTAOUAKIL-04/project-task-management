package ma.abdellah_el_moutaouakil.backend.repositories;

import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project,Long> {
    @EntityGraph(attributePaths = {"tasks"})
    Optional<Project> findWithTasksById(Long projectId);

    List<Project> findByOwner(User owner);
}
