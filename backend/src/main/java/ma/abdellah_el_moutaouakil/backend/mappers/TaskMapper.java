package ma.abdellah_el_moutaouakil.backend.mappers;

import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.request.task.TaskUpdateRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.response.task.TaskResponseDTO;
import ma.abdellah_el_moutaouakil.backend.entities.Task;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TaskMapper {

    @Autowired
    private ModelMapper modelMapper;

    public TaskResponseDTO toResponseDTO(Task task) {
        return modelMapper.map(task, TaskResponseDTO.class);
    }

    public Task toEntity(TaskRequestDTO requestDTO) {
        Task task = modelMapper.map(requestDTO, Task.class);
        task.setId(null);
        return task;
    }
    public Task updateDTOToEntity(TaskUpdateRequestDTO updateDTO) {
        return modelMapper.map(updateDTO, Task.class);
    }

    public List<TaskResponseDTO> toResponseDTOList(List<Task> tasks) {
        return tasks.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}
