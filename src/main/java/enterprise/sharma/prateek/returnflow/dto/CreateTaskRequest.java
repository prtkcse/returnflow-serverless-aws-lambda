package enterprise.sharma.prateek.returnflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(

		@NotBlank(message = "Task title is required") @Size(max = 100, message = "Title cannot exceed 100 characters") String title,

		@Size(max = 500, message = "Description cannot exceed 500 characters") String description

) {}