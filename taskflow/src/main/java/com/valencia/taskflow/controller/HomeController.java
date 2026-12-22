package com.valencia.taskflow.controller;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.service.DashboardService;
import com.valencia.taskflow.service.TaskService;

@Controller
public class HomeController {

	private final DashboardService dashboardService;
	private final TaskService taskService;
	private static final int DEFAULT_PAGE_SIZE = 5;
	private static final int MAX_PAGE_SIZE = 20;
	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title", "status", "dueDate");

	public HomeController(DashboardService dashboardService, TaskService taskService) {
		this.dashboardService = dashboardService;
		this.taskService = taskService;
	}

	@GetMapping("/")
	public String home(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) TaskStatus status, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "dueDate") String sortBy,
			@RequestParam(defaultValue = "asc") String direction, Model model) {

		// Dashboard statistics
		model.addAttribute("totalTasks", dashboardService.getTotalTasks());
		model.addAttribute("pendingTasks", dashboardService.getPendingTasks());
		model.addAttribute("completedTasks", dashboardService.getCompletedTasks());

		// Validate pagination parameters
		if (page < 0) {
			page = 0;
		}

		if (size < 1) {
			size = DEFAULT_PAGE_SIZE;
		} else if (size > MAX_PAGE_SIZE) {
			size = MAX_PAGE_SIZE;
		}

		// Validate sorting field
		if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
			sortBy = "dueDate";
		}

		// Validate sorting direction
		if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
			direction = "asc";
		}
		// Sorting configuration
		Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending().and(Sort.by("id").ascending())
				: Sort.by(sortBy).ascending().and(Sort.by("id").ascending());

		// Pagination configuration
		Pageable pageable = PageRequest.of(page, size, sort);

		// Search, filtering, and pagination
		Page<Task> taskPage = taskService.searchTasks(keyword, status, pageable);

		// Handle invalid page number
		if (taskPage.getTotalPages() > 0 && page >= taskPage.getTotalPages()) {

			page = taskPage.getTotalPages() - 1;

			pageable = PageRequest.of(page, size, sort);

			taskPage = taskService.searchTasks(keyword, status, pageable);
		}
		model.addAttribute("taskPage", taskPage);
		model.addAttribute("tasks", taskPage.getContent());

		// Preserve search and filter values
		model.addAttribute("keyword", keyword);
		model.addAttribute("selectedStatus", status);
		model.addAttribute("statuses", TaskStatus.values());

		// Pagination and sorting information
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", taskPage.getTotalPages());
		model.addAttribute("totalItems", taskPage.getTotalElements());
		model.addAttribute("size", size);
		model.addAttribute("sortBy", sortBy);
		model.addAttribute("direction", direction);

		return "home";
	}
}
