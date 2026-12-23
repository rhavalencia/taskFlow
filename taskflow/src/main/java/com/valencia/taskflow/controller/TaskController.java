
package com.valencia.taskflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.valencia.taskflow.dto.TaskRequestDTO;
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

        model.addAttribute("task", new TaskRequestDTO());

        return "task-form";
    }

    @PostMapping("/tasks")
    public String createTask(
            @Valid @ModelAttribute("task") TaskRequestDTO taskDTO,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "task-form";
        }

        if (taskDTO.getId() == null) {
            taskService.createTask(taskDTO);
        } else {
            taskService.updateTask(taskDTO);
        }

        return "redirect:/";
    }

    @GetMapping("/tasks/edit/{id}")
    public String showEditTaskForm(
            @PathVariable Long id,
            Model model) {

        Task task = taskService.getTaskById(id);

        TaskRequestDTO taskDTO = new TaskRequestDTO();

        taskDTO.setId(task.getId());
        taskDTO.setTitle(task.getTitle());
        taskDTO.setDescription(task.getDescription());
        taskDTO.setStatus(task.getStatus());
        taskDTO.setPriority(task.getPriority());
        taskDTO.setDueDate(task.getDueDate());

        model.addAttribute("task", taskDTO);

        return "task-form";
    }

    @PostMapping("/tasks/delete/{id}")
    public String deleteTask(@PathVariable Long id) {

        taskService.deleteTask(id);

        return "redirect:/";
    }
}
