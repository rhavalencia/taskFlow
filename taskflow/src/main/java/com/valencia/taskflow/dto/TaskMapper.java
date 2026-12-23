package com.valencia.taskflow.dto;

import org.springframework.stereotype.Component;

import com.valencia.taskflow.entity.Task;

@Component
public class TaskMapper {

	public Task toEntity(TaskRequestDTO dto) {

		Task task = new Task();

		task.setId(dto.getId());
		task.setTitle(dto.getTitle());
		task.setDescription(dto.getDescription());
		task.setStatus(dto.getStatus());
		task.setPriority(dto.getPriority());
		task.setDueDate(dto.getDueDate());

		return task;
	}
	
	public TaskResponseDTO toResponseDTO(Task task) {
		
		TaskResponseDTO dto = new TaskResponseDTO();
		
		dto.setId(task.getId());
		dto.setTitle(task.getTitle());
		dto.setDescription(task.getDescription());
		dto.setStatus(task.getStatus());
		dto.setPriority(task.getPriority());
		dto.setDueDate(task.getDueDate());

		return dto;
		
	}
}
