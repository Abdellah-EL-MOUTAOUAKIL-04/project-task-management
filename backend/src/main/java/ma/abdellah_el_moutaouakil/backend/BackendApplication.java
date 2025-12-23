package ma.abdellah_el_moutaouakil.backend;

import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Project;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import ma.abdellah_el_moutaouakil.backend.service.ProjectService;
import ma.abdellah_el_moutaouakil.backend.service.TaskService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

    //@Bean
    CommandLineRunner init(ProjectService projectService, TaskService taskService) {
        return args -> {
            Project project1= Project.builder()
                    .title("Project 1")
                    .description("Description 1")
                    .build();
            Project project2= Project.builder()
                    .title("Project 2")
                    .description("Description 2")
                    .build();
            projectService.createProject(project1);
            projectService.createProject(project2);

            Task task1= Task.builder()
                    .title("Task 1")
                    .description("Description Task 1")
                    .isCompleted(false)
                    .dueDate(LocalDate.now())
                    .project(project1)
                    .build();
            Task task2= Task.builder()
                    .title("Task 2")
                    .description("Description Task 2")
                    .isCompleted(true)
                    .dueDate(LocalDate.now())
                    .project(project1)
                    .build();
            Task task3= Task.builder()
                    .title("Task 3")
                    .description("Description Task 3")
                    .isCompleted(false)
                    .project(project2)
                    .build();
            taskService.createTask(task1);
            taskService.createTask(task2);
            taskService.createTask(task3);
        };
    }
}
