
package com.valencia.taskflow.taskflow.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.valencia.taskflow.controller.TaskController;
import com.valencia.taskflow.entity.Task;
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

		// Act and Assert
		mockMvc.perform(post("/tasks").param("title", "").param("description", "Test description"))
				.andExpect(status().isOk()).andExpect(view().name("task-form"))
				.andExpect(model().attributeHasFieldErrors("task", "title"));

		// Verify
		verifyNoInteractions(taskService);
	}

	@Test
	void createTask_shouldCreateNewTaskWhenValid() throws Exception {

		// Arrange
		String dueDate = LocalDate.now().plusDays(7).toString();

		// Act and Assert
		mockMvc.perform(post("/tasks").param("title", "Implement Login Feature")
				.param("description", "Develop user authentication").param("status", TaskStatus.TODO.name())
				.param("dueDate", dueDate)).andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/"));

		// Verify
		verify(taskService).createTask(any(Task.class));
	}

	@Test
	void createTask_shouldUpdateExistingTaskWhenValid() throws Exception {

		// Arrange
		String dueDate = LocalDate.now().plusDays(7).toString();

		// Act and Assert
		mockMvc.perform(post("/tasks").param("id", "1").param("title", "Updated Login Feature")
				.param("description", "Updated authentication module").param("status", TaskStatus.IN_PROGRESS.name())
				.param("dueDate", dueDate)).andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/"));

		// Verify
		verify(taskService).updateTask(any(Task.class));

		// Ensure createTask was not called
		verify(taskService, never()).createTask(any(Task.class));
	}

	@Test
	void showEditTaskForm_shouldReturnTaskFormWithExistingTask() throws Exception {

		// Arrange
		Task task = new Task();
		task.setId(1L);
		task.setTitle("Implement Login Feature");
		task.setDescription("Develop authentication module");
		task.setStatus(TaskStatus.TODO);
		task.setDueDate(LocalDate.now().plusDays(7));

		when(taskService.getTaskById(1L)).thenReturn(task);

		// Act and Assert
		mockMvc.perform(get("/tasks/edit/1")).andExpect(status().isOk()).andExpect(view().name("task-form"))
				.andExpect(model().attribute("task", task));

		// Verify
		verify(taskService).getTaskById(1L);
	}

	@Test
	void deleteTask_shouldDeleteTaskAndRedirectToHome() throws Exception {

		// Arrange
		Long taskId = 1L;

		// Act and Assert
		mockMvc.perform(post("/tasks/delete/{id}", taskId)).andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/"));

		// Verify
		verify(taskService).deleteTask(taskId);
	}

	@Test
	void showEditTaskForm_shouldReturn404WhenTaskDoesNotExist() throws Exception {

		// Arrange
		Long taskId = 999L;

		when(taskService.getTaskById(taskId)).thenThrow(new TaskNotFoundException(taskId));

		// Act and Assert
		mockMvc.perform(get("/tasks/edit/{id}", taskId)).andExpect(status().isNotFound())
				.andExpect(view().name("error/404")).andExpect(model().attributeExists("errorMessage"));

		// Verify
		verify(taskService).getTaskById(taskId);
	}

}
