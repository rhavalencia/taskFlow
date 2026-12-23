
package com.valencia.taskflow.taskflow.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

	@BeforeEach
	void setUp() {
		taskRepository.deleteAll();
	}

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

	@Test
	void shouldFindTasksByStatus() {
		Task todoTask = new Task();
		todoTask.setTitle("Write Documentation");
		todoTask.setDescription("Prepare project documentation");
		todoTask.setStatus(TaskStatus.TODO);
		todoTask.setDueDate(LocalDate.now().plusDays(5));

		Task completedTask = new Task();
		completedTask.setTitle("Fix Login Bug");
		completedTask.setDescription("Resolve authentication issue");
		completedTask.setStatus(TaskStatus.COMPLETED);
		completedTask.setDueDate(LocalDate.now().plusDays(3));

		taskRepository.save(todoTask);
		taskRepository.save(completedTask);
		taskRepository.flush();

		Pageable pageable = PageRequest.of(0, 10);

		Page<Task> results = taskRepository.findByStatus(TaskStatus.TODO, pageable);

		assertEquals(1, results.getTotalElements());
		assertEquals("Write Documentation", results.getContent().get(0).getTitle());
		assertEquals(TaskStatus.TODO, results.getContent().get(0).getStatus());
	}
}
