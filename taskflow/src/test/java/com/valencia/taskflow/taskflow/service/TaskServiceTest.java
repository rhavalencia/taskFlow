package com.valencia.taskflow.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.repository.TaskRepository;
import com.valencia.taskflow.service.TaskService;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

	@Mock
	private TaskRepository taskRepository;

	@InjectMocks
	private TaskService taskService;

	@Test
	void createTask_shouldSaveAndReturnTask() {

		// Arrange
		Task task = new Task();

		task.setTitle("Learn Mockito");
		task.setDescription("Practice with unit testing");
		task.setStatus(TaskStatus.TODO);
		task.setDueDate(LocalDate.now());

		when(taskRepository.save(task)).thenReturn(task);

		// Act
		Task savedTask = taskService.createTask(task);

		// Assert
		assertSame(task, savedTask);

		verify(taskRepository, times(1)).save(task);
	}

	@Test
	void getTaskById_shouldReturnTask_whenTaskExists() {
		// Arrange
		Long taskId = 1L;

		Task task = new Task();
		task.setId(taskId);
		task.setTitle("Learn Spring Boot");
		task.setStatus(TaskStatus.TODO);
		task.setDueDate(LocalDate.now());

		when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

		// Act
		Task result = taskService.getTaskById(taskId);

		// Assert
		assertSame(task, result);

		verify(taskRepository, times(1)).findById(taskId);
	}

	@Test
	void getTaskById_shouldThrowException_whenTaskDoesNotExist() {

		// Arrange
		Long taskId = 999L;

		when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

		// Act and Assert
		assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(taskId));

		verify(taskRepository, times(1)).findById(taskId);
	}

	@Test
	void updateTask_shouldUpdateExistingTask() {
		// Arrange
		Long taskId = 1L;

		Task existingTask = new Task();
		existingTask.setId(taskId);
		existingTask.setTitle("Old Title");
		existingTask.setDescription("Old Description");
		existingTask.setStatus(TaskStatus.TODO);
		existingTask.setDueDate(LocalDate.now());

		Task updatedTask = new Task();
		updatedTask.setId(taskId);
		updatedTask.setTitle("Updated Title");
		updatedTask.setDescription("Updated Description");
		updatedTask.setStatus(TaskStatus.IN_PROGRESS);
		updatedTask.setDueDate(LocalDate.now().plusDays(5));
		
		// Stub
		when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));
		
		// Act
		Task result = taskService.updateTask(updatedTask);

		// Assert
		assertSame(existingTask, result);
		assertEquals("Updated Title", result.getTitle());
		assertEquals("Updated Description", result.getDescription());
		assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
		assertEquals(LocalDate.now().plusDays(5), result.getDueDate());

		verify(taskRepository, times(1)).findById(taskId);
		verify(taskRepository, never()).save(any(Task.class));
	}

}
