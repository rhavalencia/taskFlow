package com.valencia.taskflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
	public String home(Model model) {

		model.addAttribute("totalTasks", dashboardService.getTotalTasks());

		model.addAttribute("pendingTasks", dashboardService.getPendingTasks());

		model.addAttribute("completedTasks", dashboardService.getCompletedTasks());

		model.addAttribute("tasks", taskService.getAllTasks());
		
		return "home";
	}
}
