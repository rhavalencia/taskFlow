
package com.valencia.taskflow.taskflow.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.test.context.ActiveProfiles;
import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.repository.TaskRepository;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
class TaskRepositoryTest {

	@Autowired
	private TaskRepository taskRepository;

	@Test
	void shouldSaveAndRetrieveTask() {

		// Arrange
		Task task = new Task();
		task.setTitle("Implement Repository Testing");
		task.setDescription("Practice JPA integration testing");
		task.setStatus(TaskStatus.TODO);
		task.setDueDate(LocalDate.now().plusDays(7));

		// Act
		Task savedTask = taskRepository.saveAndFlush(task);

		Optional<Task> retrievedTask = taskRepository.findById(savedTask.getId());

		// Assert
		assertNotNull(savedTask.getId());
		assertTrue(retrievedTask.isPresent());

		assertEquals("Implement Repository Testing", retrievedTask.get().getTitle());

		assertEquals(TaskStatus.TODO, retrievedTask.get().getStatus());
	}
}
