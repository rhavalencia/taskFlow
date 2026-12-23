package com.valencia.taskflow.taskflow.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.valencia.taskflow.controller.TaskController;
import com.valencia.taskflow.dto.TaskRequestDTO;
import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskPriority;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.service.TaskService;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TaskService taskService;

	@Test
	void showCreateTaskForm_shouldReturnTaskForm() throws Exception {

		mockMvc.perform(get("/tasks/new")).andExpect(status().isOk()).andExpect(view().name("task-form"))
				.andExpect(model().attributeExists("task"));
	}

	@Test
	void createTask_shouldReturnFormWhenValidationFails() throws Exception {

		mockMvc.perform(post("/tasks").param("title", "").param("description", "Test description"))
				.andExpect(status().isOk()).andExpect(view().name("task-form"))
				.andExpect(model().attributeHasFieldErrors("task", "title"));

		verifyNoInteractions(taskService);
	}

	@Test
	void createTask_shouldCreateNewTaskWhenValid() throws Exception {

		String dueDate = LocalDate.now().plusDays(7).toString();

		mockMvc.perform(post("/tasks").param("title", "Implement Login Feature")
				.param("description", "Develop user authentication").param("status", TaskStatus.TODO.name())
				.param("priority", TaskPriority.HIGH.name()).param("dueDate", dueDate))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/"));

		verify(taskService).createTask(any(TaskRequestDTO.class));
	}

	@Test
	void createTask_shouldUpdateExistingTaskWhenValid() throws Exception {

		String dueDate = LocalDate.now().plusDays(7).toString();

		mockMvc.perform(post("/tasks").param("id", "1").param("title", "Updated Login Feature")
				.param("description", "Updated authentication module").param("status", TaskStatus.IN_PROGRESS.name())
				.param("priority", TaskPriority.LOW.name()).param("dueDate", dueDate))
				.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/"));

		verify(taskService).updateTask(any(TaskRequestDTO.class));

		verify(taskService, never()).createTask(any(TaskRequestDTO.class));
	}

	@Test
	void showEditTaskForm_shouldReturnTaskFormWithExistingTask() throws Exception {

		Task task = new Task();
		task.setId(1L);
		task.setTitle("Implement Login Feature");
		task.setDescription("Develop authentication module");
		task.setStatus(TaskStatus.TODO);
		task.setPriority(TaskPriority.MEDIUM);
		task.setDueDate(LocalDate.now().plusDays(7));

		when(taskService.getTaskById(1L)).thenReturn(task);

		mockMvc.perform(get("/tasks/edit/1")).andExpect(status().isOk()).andExpect(view().name("task-form"))
				.andExpect(model().attributeExists("task"));

		verify(taskService).getTaskById(1L);
	}

	@Test
	void deleteTask_shouldDeleteTaskAndRedirectToHome() throws Exception {

		Long taskId = 1L;

		mockMvc.perform(post("/tasks/delete/{id}", taskId)).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/"));

		verify(taskService).deleteTask(taskId);
	}

	@Test
	void showEditTaskForm_shouldReturn404WhenTaskDoesNotExist() throws Exception {

		Long taskId = 999L;

		when(taskService.getTaskById(taskId)).thenThrow(new TaskNotFoundException(taskId));

		mockMvc.perform(get("/tasks/edit/{id}", taskId)).andExpect(status().isNotFound())
				.andExpect(view().name("error/404")).andExpect(model().attributeExists("errorMessage"));

		verify(taskService).getTaskById(taskId);
	}
}