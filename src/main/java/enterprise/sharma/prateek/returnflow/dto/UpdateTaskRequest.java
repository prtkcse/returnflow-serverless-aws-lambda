package enterprise.sharma.prateek.returnflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateTaskRequest(

		@NotBlank(message = "Status is required") @Pattern(regexp = "PENDING|COMPLETED", message = "Status must be PENDING or COMPLETED") 
		String status

) {

}
