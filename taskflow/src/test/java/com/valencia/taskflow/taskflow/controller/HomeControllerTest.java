
package com.valencia.taskflow.taskflow.controller;

import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.isNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.valencia.taskflow.controller.HomeController;
import com.valencia.taskflow.entity.Task;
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

	@Test
	void home_shouldResetNegativePageToZero() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

		// Act
		mockMvc.perform(get("/").param("page", "-1"));

		// Assert
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Pageable capturedPageable = pageableCaptor.getValue();

		assertEquals(0, capturedPageable.getPageNumber());
	}

	@Test
	void home_shouldUseDefaultPageSizeWhenSizeIsZero() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

		// Act
		mockMvc.perform(get("/").param("size", "0"));

		// Assert
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Pageable capturedPageable = pageableCaptor.getValue();

		assertEquals(5, capturedPageable.getPageSize());
	}

	@Test
	void home_shouldCapPageSizeAtTwenty() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

		// Act
		mockMvc.perform(get("/").param("size", "50"));

		// Assert
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Pageable capturedPageable = pageableCaptor.getValue();

		assertEquals(20, capturedPageable.getPageSize());
	}

	@Test
	void home_shouldUseDefaultSortFieldWhenInvalidSortFieldIsProvided() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

		// Act and Assert
		mockMvc.perform(get("/").param("sortBy", "password")).andExpect(status().isOk())
				.andExpect(model().attribute("sortBy", "dueDate"));

		// Capture Pageable
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Pageable capturedPageable = pageableCaptor.getValue();

		assertEquals("dueDate", capturedPageable.getSort().getOrderFor("dueDate").getProperty());
	}

	@Test
	void home_shouldUseAscendingWhenInvalidDirectionIsProvided() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

		// Act and Assert
		mockMvc.perform(get("/").param("direction", "random")).andExpect(status().isOk())
				.andExpect(model().attribute("direction", "asc"));

		// Capture Pageable
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Pageable capturedPageable = pageableCaptor.getValue();

		assertTrue(capturedPageable.getSort().getOrderFor("dueDate").isAscending());
	}

	@Test
	void home_shouldRedirectToLastValidPageWhenRequestedPageIsOutOfRange() throws Exception {

		// Arrange
		Page<Task> requestedPage = mock();
		when(requestedPage.getTotalPages()).thenReturn(3);
		when(requestedPage.getTotalElements()).thenReturn(12L);
		when(requestedPage.getContent()).thenReturn(List.of());

		Page<Task> lastValidPage = mock();
		when(lastValidPage.getTotalPages()).thenReturn(3);
		when(lastValidPage.getTotalElements()).thenReturn(12L);
		when(lastValidPage.getContent()).thenReturn(List.of());

		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(requestedPage)
				.thenReturn(lastValidPage);

		// Act and Assert
		mockMvc.perform(get("/").param("page", "10").param("size", "5")).andExpect(status().isOk())
				.andExpect(view().name("home")).andExpect(model().attribute("currentPage", 2))
				.andExpect(model().attribute("totalPages", 3)).andExpect(model().attribute("totalItems", 12L));

		// Verify service was called twice
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService, times(2)).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		List<Pageable> capturedPageables = pageableCaptor.getAllValues();

		assertEquals(10, capturedPageables.get(0).getPageNumber());
		assertEquals(2, capturedPageables.get(1).getPageNumber());
	}

	@Test
	void home_shouldNotRetryWhenDatabaseIsEmpty() throws Exception {

		// Arrange
		Page<Task> emptyPage = Page.empty(PageRequest.of(0, 5));

		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class))).thenReturn(emptyPage);

		// Act and Assert
		mockMvc.perform(get("/").param("page", "0").param("size", "5")).andExpect(status().isOk())
				.andExpect(view().name("home")).andExpect(model().attribute("currentPage", 0))
				.andExpect(model().attribute("totalPages", 0)).andExpect(model().attribute("totalItems", 0L))
				.andExpect(model().attribute("tasks", List.of()));

		// Verify only one service call
		verify(taskService, times(1)).searchTasks(isNull(), isNull(), any(Pageable.class));
	}

	@Test
	void home_shouldApplyAscendingSortWithIdAsSecondarySort() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class)))
				.thenReturn(Page.empty(PageRequest.of(0, 5)));

		// Act
		mockMvc.perform(get("/").param("sortBy", "dueDate").param("direction", "asc"));

		// Assert
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Sort sort = pageableCaptor.getValue().getSort();

		assertTrue(sort.getOrderFor("dueDate").isAscending());
		assertTrue(sort.getOrderFor("id").isAscending());
	}

	@Test
	void home_shouldApplyDescendingSortWithIdAsSecondarySort() throws Exception {

		// Arrange
		when(taskService.searchTasks(isNull(), isNull(), any(Pageable.class)))
				.thenReturn(Page.empty(PageRequest.of(0, 5)));

		// Act
		mockMvc.perform(get("/").param("sortBy", "dueDate").param("direction", "desc"));

		// Assert
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

		verify(taskService).searchTasks(isNull(), isNull(), pageableCaptor.capture());

		Sort sort = pageableCaptor.getValue().getSort();

		assertTrue(sort.getOrderFor("dueDate").isDescending());
		assertTrue(sort.getOrderFor("id").isAscending());
	}
}
