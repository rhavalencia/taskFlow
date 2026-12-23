
package com.valencia.taskflow.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.valencia.taskflow.dto.TaskMapper;
import com.valencia.taskflow.dto.TaskRequestDTO;
import com.valencia.taskflow.dto.TaskResponseDTO;
import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskPriority;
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

	@Mock
	private TaskMapper taskMapper;

	@Test
	void createTask_shouldMapSaveAndReturnResponseDTO() {

		// Arrange
		TaskRequestDTO requestDTO = new TaskRequestDTO();
		requestDTO.setTitle("Learn Spring Boot");
		requestDTO.setPriority(TaskPriority.HIGH);

		Task task = new Task();
		task.setTitle("Learn Spring Boot");
		task.setPriority(TaskPriority.HIGH);

		TaskResponseDTO responseDTO = new TaskResponseDTO();
		responseDTO.setTitle("Learn Spring Boot");
		responseDTO.setPriority(TaskPriority.HIGH);

		when(taskMapper.toEntity(requestDTO)).thenReturn(task);
		when(taskRepository.save(task)).thenReturn(task);
		when(taskMapper.toResponseDTO(task)).thenReturn(responseDTO);

		// Act
		TaskResponseDTO result = taskService.createTask(requestDTO);

		// Assert
		assertSame(responseDTO, result);
		assertEquals("Learn Spring Boot", result.getTitle());
		assertEquals(TaskPriority.HIGH, result.getPriority());

		verify(taskMapper).toEntity(requestDTO);
		verify(taskRepository).save(task);
		verify(taskMapper).toResponseDTO(task);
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
		existingTask.setPriority(TaskPriority.HIGH);

		TaskRequestDTO requestDTO = new TaskRequestDTO();
		requestDTO.setId(taskId);
		requestDTO.setTitle("Updated Title");
		requestDTO.setDescription("Updated Description");
		requestDTO.setStatus(TaskStatus.IN_PROGRESS);
		requestDTO.setDueDate(LocalDate.now().plusDays(5));
		requestDTO.setPriority(TaskPriority.LOW);

		TaskResponseDTO responseDTO = new TaskResponseDTO();
		responseDTO.setId(taskId);
		responseDTO.setTitle("Updated Title");
		responseDTO.setDescription("Updated Description");
		responseDTO.setStatus(TaskStatus.IN_PROGRESS);
		responseDTO.setDueDate(LocalDate.now().plusDays(5));
		responseDTO.setPriority(TaskPriority.LOW);

		when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));

		when(taskMapper.toResponseDTO(existingTask)).thenReturn(responseDTO);

		// Act
		TaskResponseDTO result = taskService.updateTask(requestDTO);

		// Assert
		assertSame(responseDTO, result);
		assertEquals("Updated Title", result.getTitle());
		assertEquals("Updated Description", result.getDescription());
		assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
		assertEquals(LocalDate.now().plusDays(5), result.getDueDate());
		assertEquals(TaskPriority.LOW, result.getPriority());

		verify(taskRepository).findById(taskId);
		verify(taskMapper).toResponseDTO(existingTask);
		verify(taskRepository, never()).save(any(Task.class));
	}

	@Test
	void createTask_shouldUseMediumPriorityByDefault() {

		// Arrange
		Task task = new Task();

		// Act
		TaskPriority priority = task.getPriority();

		// Assert
		assertEquals(TaskPriority.MEDIUM, priority);
	}

	@Test
	void deleteTask_shouldDeleteTask_whenTaskExists() {

		// Arrange
		Long taskId = 1L;

		Task existingTask = new Task();
		existingTask.setId(taskId);
		existingTask.setTitle("Task to Delete");
		existingTask.setStatus(TaskStatus.TODO);
		existingTask.setDueDate(LocalDate.now());

		when(taskRepository.findById(taskId)).thenReturn(Optional.of(existingTask));

		// Act
		taskService.deleteTask(taskId);

		// Assert
		verify(taskRepository, times(1)).findById(taskId);
		verify(taskRepository, times(1)).delete(existingTask);
	}

	@Test
	void deleteTask_shouldThrowException_whenTaskDoesNotExist() {

		// Arrange
		Long taskId = 999L;

		when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

		// Act and Assert
		assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(taskId));

		// Verify deletion was never attempted
		verify(taskRepository, never()).delete(any(Task.class));
	}

	@Test
	void searchTasks_shouldFilterByKeywordAndStatus() {

		// Arrange
		String keyword = "Java";
		TaskStatus status = TaskStatus.TODO;

		Pageable pageable = PageRequest.of(0, 5);

		Task task = new Task();
		task.setId(1L);
		task.setTitle("Learn Java");
		task.setStatus(TaskStatus.TODO);
		task.setDueDate(LocalDate.now());

		Page<Task> expectedPage = new PageImpl<>(List.of(task), pageable, 1);

		when(taskRepository.findByTitleContainingIgnoreCaseAndStatus(keyword, status, pageable))
				.thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(keyword, status, pageable);

		// Assert
		assertEquals(1, result.getTotalElements());
		assertSame(task, result.getContent().get(0));

		verify(taskRepository).findByTitleContainingIgnoreCaseAndStatus(eq("Java"), eq(TaskStatus.TODO), eq(pageable));
	}

	@Test
	void searchTasks_shouldFilterByKeywordOnly() {

		// Arrange
		String keyword = "Java";
		Pageable pageable = PageRequest.of(0, 5);

		Task task = new Task();
		task.setId(2L);
		task.setTitle("Java Backend Development");
		task.setStatus(TaskStatus.IN_PROGRESS);
		task.setDueDate(LocalDate.now());

		Page<Task> expectedPage = new PageImpl<>(List.of(task), pageable, 1);

		when(taskRepository.findByTitleContainingIgnoreCase(keyword, pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(keyword, null, pageable);

		// Assert
		assertEquals(1, result.getTotalElements());
		assertSame(task, result.getContent().get(0));

		verify(taskRepository, times(1)).findByTitleContainingIgnoreCase(keyword, pageable);
	}

	@Test
	void searchTasks_shouldFilterByStatusOnly() {

		// Arrange
		TaskStatus status = TaskStatus.IN_PROGRESS;
		Pageable pageable = PageRequest.of(0, 5);

		Task task = new Task();
		task.setId(3L);
		task.setTitle("Build TaskFlow");
		task.setStatus(TaskStatus.IN_PROGRESS);
		task.setDueDate(LocalDate.now());

		Page<Task> expectedPage = new PageImpl<>(List.of(task), pageable, 1);

		when(taskRepository.findByStatus(status, pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(null, status, pageable);

		// Assert
		assertEquals(1, result.getTotalElements());
		assertSame(task, result.getContent().get(0));

		verify(taskRepository, times(1)).findByStatus(status, pageable);
	}

	@Test
	void searchTasks_shouldReturnAllTasks_whenNoFiltersProvided() {

		// Arrange
		Pageable pageable = PageRequest.of(0, 5);

		Task task1 = new Task();
		task1.setId(1L);
		task1.setTitle("Learn Java");
		task1.setStatus(TaskStatus.TODO);
		task1.setDueDate(LocalDate.now());

		Task task2 = new Task();
		task2.setId(2L);
		task2.setTitle("Build TaskFlow");
		task2.setStatus(TaskStatus.IN_PROGRESS);
		task2.setDueDate(LocalDate.now());

		Page<Task> expectedPage = new PageImpl<>(List.of(task1, task2), pageable, 2);

		when(taskRepository.findAll(pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(null, null, pageable);

		// Assert
		assertEquals(2, result.getTotalElements());
		assertEquals(2, result.getContent().size());
		assertSame(task1, result.getContent().get(0));
		assertSame(task2, result.getContent().get(1));

		verify(taskRepository, times(1)).findAll(pageable);
	}


	@Test
	void searchTasks_shouldReturnAllTasks_whenKeywordIsBlank() {

		// Arrange
		String keyword = "";
		Pageable pageable = PageRequest.of(0, 5);

		Page<Task> expectedPage = new PageImpl<>(List.of(), pageable, 0);

		when(taskRepository.findAll(pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(keyword, null, pageable);

		// Assert
		assertEquals(0, result.getTotalElements());

		verify(taskRepository).findAll(pageable);

		verify(taskRepository, never()).findByTitleContainingIgnoreCase(any(String.class), any(Pageable.class));
	}

	@Test
	void searchTasks_shouldReturnAllTasks_whenKeywordContainsOnlyWhitespace() {

		// Arrange
		String keyword = "   ";
		Pageable pageable = PageRequest.of(0, 5);

		Page<Task> expectedPage = new PageImpl<>(List.of(), pageable, 0);

		when(taskRepository.findAll(pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(keyword, null, pageable);

		// Assert
		assertEquals(0, result.getTotalElements());

		verify(taskRepository).findAll(pageable);

		verify(taskRepository, never()).findByTitleContainingIgnoreCase(any(String.class), any(Pageable.class));
	}

	@Test
	void searchTasks_shouldFilterByStatus_whenKeywordIsNull() {

		// Arrange
		Pageable pageable = PageRequest.of(0, 5);
		TaskStatus status = TaskStatus.TODO;

		Page<Task> expectedPage = new PageImpl<>(List.of(), pageable, 0);

		when(taskRepository.findByStatus(status, pageable)).thenReturn(expectedPage);

		// Act
		Page<Task> result = taskService.searchTasks(null, status, pageable);

		// Assert
		assertEquals(0, result.getTotalElements());

		verify(taskRepository).findByStatus(status, pageable);

		verify(taskRepository, never()).findAll(pageable);
	}

}
