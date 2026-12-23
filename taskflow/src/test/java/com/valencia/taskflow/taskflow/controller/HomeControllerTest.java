
package com.valencia.taskflow.taskflow.controller;

import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.valencia.taskflow.controller.HomeController;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.service.DashboardService;
import com.valencia.taskflow.service.TaskService;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DashboardService dashboardService;

	@MockitoBean
	private TaskService taskService;

	@Test
	void home_shouldReturnHomeView() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any())).thenReturn(Page.empty());

		// Act and Assert
		mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("home"))
				.andExpect(model().attributeExists("taskPage")).andExpect(model().attributeExists("tasks"))
				.andExpect(model().attributeExists("totalTasks")).andExpect(model().attributeExists("pendingTasks"))
				.andExpect(model().attributeExists("completedTasks"));
	}

	@Test
	void home_shouldPassSearchParametersToTaskService() throws Exception {

		// Arrange
		when(taskService.searchTasks(eq("report"), eq(TaskStatus.IN_PROGRESS), any(Pageable.class)))
				.thenReturn(Page.empty());

		// Act
		mockMvc.perform(get("/").param("keyword", "report").param("status", "IN_PROGRESS").param("page", "0")
				.param("size", "5").param("sortBy", "dueDate").param("direction", "asc"))

				// Assert
				.andExpect(status().isOk()).andExpect(view().name("home"));

		// Verify
		verify(taskService).searchTasks(eq("report"), eq(TaskStatus.IN_PROGRESS), any(Pageable.class));
	}
}
