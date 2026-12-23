package com.valencia.taskflow.taskflow.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.valencia.taskflow.dto.TaskMapper;
import com.valencia.taskflow.dto.TaskRequestDTO;
import com.valencia.taskflow.dto.TaskResponseDTO;
import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskPriority;
import com.valencia.taskflow.entity.TaskStatus;

class TaskMapperTest {

    private TaskMapper taskMapper;

    @BeforeEach
    void setUp() {
        taskMapper = new TaskMapper();
    }

    @Test
    void toEntity_shouldCopyAllFields() {

        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setId(1L);
        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Study DTO mapping");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(LocalDate.of(2026, 12, 30));

        // Act
        Task task = taskMapper.toEntity(dto);

        // Assert
        assertEquals(dto.getId(), task.getId());
        assertEquals(dto.getTitle(), task.getTitle());
        assertEquals(dto.getDescription(), task.getDescription());
        assertEquals(dto.getStatus(), task.getStatus());
        assertEquals(dto.getPriority(), task.getPriority());
        assertEquals(dto.getDueDate(), task.getDueDate());
    }

    @Test
    void toResponseDTO_shouldCopyAllFields() {

        // Arrange
        Task task = new Task();

        task.setId(2L);
        task.setTitle("Unit Testing");
        task.setDescription("Learn JUnit 5");
        task.setStatus(TaskStatus.COMPLETED);
        task.setPriority(TaskPriority.LOW);
        task.setDueDate(LocalDate.of(2026, 12, 31));

        // Act
        TaskResponseDTO dto = taskMapper.toResponseDTO(task);

        // Assert
        assertEquals(task.getId(), dto.getId());
        assertEquals(task.getTitle(), dto.getTitle());
        assertEquals(task.getDescription(), dto.getDescription());
        assertEquals(task.getStatus(), dto.getStatus());
        assertEquals(task.getPriority(), dto.getPriority());
        assertEquals(task.getDueDate(), dto.getDueDate());
    }

    @Test
    void toEntity_shouldPreserveNullDescription() {

        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Task without description");
        dto.setDescription(null);

        // Act
        Task task = taskMapper.toEntity(dto);

        // Assert
        assertNull(task.getDescription());
    }

    @Test
    void toEntity_shouldPreserveNullId() {

        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setId(null);
        dto.setTitle("New Task");

        // Act
        Task task = taskMapper.toEntity(dto);

        // Assert
        assertNull(task.getId());
    }
    
    @Test
    void toEntity_shouldPreserveNullPriority() {

        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setPriority(null);

        // Act
        Task task = taskMapper.toEntity(dto);

        // Assert
        assertNull(task.getPriority());
    }
}