package com.valencia.taskflow.controller;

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

	public HomeController(DashboardService dashboardService, TaskService taskService) {
		this.dashboardService = dashboardService;
		this.taskService = taskService;
	}

	@GetMapping("/")
	public String home(
	        @RequestParam(required = false) String keyword,
	        @RequestParam(required = false) TaskStatus status,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "5") int size,
	        @RequestParam(defaultValue = "dueDate") String sortBy,
	        @RequestParam(defaultValue = "asc") String direction,
	        Model model) {

	    // Dashboard statistics
	    model.addAttribute("totalTasks", dashboardService.getTotalTasks());
	    model.addAttribute("pendingTasks", dashboardService.getPendingTasks());
	    model.addAttribute("completedTasks", dashboardService.getCompletedTasks());

	    // Sorting configuration
	    Sort sort = direction.equalsIgnoreCase("desc")
	            ? Sort.by(sortBy).descending()
	            : Sort.by(sortBy).ascending();

	    // Pagination configuration
	    Pageable pageable = PageRequest.of(page, size, sort);

	    // Search, filtering, and pagination
	    Page<Task> taskPage =
	            taskService.searchTasks(keyword, status, pageable);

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
