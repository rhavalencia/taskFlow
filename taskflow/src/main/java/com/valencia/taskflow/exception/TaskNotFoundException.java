package com.valencia.taskflow.exception;

public class TaskNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public TaskNotFoundException(Long id) {
		super("Task with ID " + id + " was not found.");
	}
}
