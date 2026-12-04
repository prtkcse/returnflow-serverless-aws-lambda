package enterprise.sharma.prateek.returnflow.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import enterprise.sharma.prateek.returnflow.dto.CreateTaskRequest;
import enterprise.sharma.prateek.returnflow.dto.UpdateTaskRequest;
import enterprise.sharma.prateek.returnflow.exception.TaskNotFoundException;
import enterprise.sharma.prateek.returnflow.model.Task;
import enterprise.sharma.prateek.returnflow.repository.TaskRepository;

@Service
public class TaskService {

	private final TaskRepository taskRepository;

	public TaskService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public Task createTask(CreateTaskRequest request) {

		Task task = new Task(UUID.randomUUID().toString(), request.title(),
				request.description() == null ? "" : request.description(), "PENDING", Instant.now());

		taskRepository.save(task);

		return task;
	}

	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

	public Task getTask(String id) {

		Task task = taskRepository.findById(id);

		if (task == null) {
			throw new TaskNotFoundException("Task not found with ID: " + id);
		}

		return task;
	}

	public Task updateTask(String id, UpdateTaskRequest request) {

		getTask(id);

		taskRepository.updateStatus(id, request.status());

		return getTask(id);
	}

	public void deleteTask(String id) {

		getTask(id);

		taskRepository.delete(id);
	}

}
