package enterprise.sharma.prateek.returnflow.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import enterprise.sharma.prateek.returnflow.dto.CreateTaskRequest;
import enterprise.sharma.prateek.returnflow.dto.UpdateTaskRequest;
import enterprise.sharma.prateek.returnflow.model.Task;
import enterprise.sharma.prateek.returnflow.service.TaskService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tasks")
public class TaskController {

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@PostMapping
	public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequest request) {

		Task task = taskService.createTask(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	@GetMapping
	public ResponseEntity<List<Task>> getAllTasks() {

		return ResponseEntity.ok(taskService.getAllTasks());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Task> getTask(@PathVariable String id) {

		return ResponseEntity.ok(taskService.getTask(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<Task> updateTask(@PathVariable String id, @Valid @RequestBody UpdateTaskRequest request) {

		return ResponseEntity.ok(taskService.updateTask(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTask(@PathVariable String id) {

		taskService.deleteTask(id);

		return ResponseEntity.noContent().build();
	}

}
