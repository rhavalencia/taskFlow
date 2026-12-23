package com.valencia.taskflow.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.valencia.taskflow.dto.TaskMapper;
import com.valencia.taskflow.dto.TaskRequestDTO;
import com.valencia.taskflow.dto.TaskResponseDTO;
import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.repository.TaskRepository;


@Service
public class TaskService {
	private final TaskRepository taskRepository;
	private final TaskMapper taskMapper;

	public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
	    this.taskRepository = taskRepository;
	    this.taskMapper = taskMapper;
	}

	
	@Transactional
	public TaskResponseDTO createTask(TaskRequestDTO dto) {

	    Task task = taskMapper.toEntity(dto);

	    Task savedTask = taskRepository.save(task);

	    return taskMapper.toResponseDTO(savedTask);
	}

	@Transactional(readOnly = true)
	public Task getTaskById(Long id) {
		return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
	}
	
	@Transactional
	public TaskResponseDTO updateTask(TaskRequestDTO dto) {

	    Task existingTask = getTaskById(dto.getId());

	    existingTask.setTitle(dto.getTitle());
	    existingTask.setDescription(dto.getDescription());
	    existingTask.setStatus(dto.getStatus());
	    existingTask.setDueDate(dto.getDueDate());
	    existingTask.setPriority(dto.getPriority());

	    return taskMapper.toResponseDTO(existingTask);
	}
	
	@Transactional
	public void deleteTask(Long id) {

		Task existingTask = getTaskById(id);

		taskRepository.delete(existingTask);
	}
	
	@Transactional(readOnly = true)
	public Page<Task> searchTasks(String keyword, TaskStatus status, Pageable pageable) {

		if (keyword != null && !keyword.isBlank() && status != null) {

			return taskRepository.findByTitleContainingIgnoreCaseAndStatus(keyword, status, pageable);

		} else if (keyword != null && !keyword.isBlank()) {

			return taskRepository.findByTitleContainingIgnoreCase(keyword, pageable);

		} else if (status != null) {

			return taskRepository.findByStatus(status, pageable);

		} else {

			return taskRepository.findAll(pageable);
		}
	}
	

}
