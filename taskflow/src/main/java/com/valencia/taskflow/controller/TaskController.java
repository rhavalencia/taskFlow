package com.valencia.taskflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.service.TaskService;

import jakarta.validation.Valid;

@Controller
public class TaskController {
	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping("/tasks/new")
	public String showCreateTaskForm(Model model) {

		model.addAttribute("task", new Task());

		return "task-form";
	}

	@PostMapping("/tasks")
	public String createTask(
	        @Valid @ModelAttribute Task task,
	        BindingResult bindingResult) {

	    if (bindingResult.hasErrors()) {
	        return "task-form";
	    }

	    if (task.getId() == null) {
	        taskService.createTask(task);
	    } else {
	        taskService.updateTask(task);
	    }

	    return "redirect:/";
	}
	
	@GetMapping("/tasks/edit/{id}")
	public String showEditTaskForm(@PathVariable Long id, Model model) {
		
	 Task task = taskService.getTaskById(id);
	 
	 model.addAttribute("task", task);
	 
	 return "task-form";
	}
	
	@PostMapping("/tasks/delete/{id}")
	public String deleteTask(@PathVariable Long id) {
		
		taskService.deleteTask(id);
		
		return "redirect:/";
	}
}
