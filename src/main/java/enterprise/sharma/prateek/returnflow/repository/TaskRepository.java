package enterprise.sharma.prateek.returnflow.repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import enterprise.sharma.prateek.returnflow.model.Task;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;

@Repository
public class TaskRepository {

	private final DynamoDbClient dynamoDbClient;

	private final String tableName;

	public TaskRepository(DynamoDbClient dynamoDbClient, @Value("${aws.dynamodb.table-name}") String tableName) {

		this.dynamoDbClient = dynamoDbClient;
		this.tableName = tableName;
	}

	public void save(Task task) {

		Map<String, AttributeValue> item = Map.of("id", stringValue(task.getId()), "title",
				stringValue(task.getTitle()), "description", stringValue(task.getDescription()), "status",
				stringValue(task.getStatus()), "createdAt", stringValue(task.getCreatedAt().toString()));

		PutItemRequest request = PutItemRequest.builder().tableName(tableName).item(item).build();

		dynamoDbClient.putItem(request);
	}

	public List<Task> findAll() {

		ScanRequest request = ScanRequest.builder().tableName(tableName).build();

		return dynamoDbClient.scan(request).items().stream().map(this::toTask).collect(Collectors.toList());
	}

	public Task findById(String id) {

		GetItemRequest request = GetItemRequest.builder().tableName(tableName).key(Map.of("id", stringValue(id)))
				.consistentRead(true).build();

		Map<String, AttributeValue> item = dynamoDbClient.getItem(request).item();

		if (item == null || item.isEmpty()) {
			return null;
		}

		return toTask(item);
	}

	public void updateStatus(String id, String status) {

		UpdateItemRequest request = UpdateItemRequest.builder().tableName(tableName).key(Map.of("id", stringValue(id)))
				.updateExpression("SET #taskStatus = :status").conditionExpression("attribute_exists(id)")
				.expressionAttributeNames(Map.of("#taskStatus", "status"))
				.expressionAttributeValues(Map.of(":status", stringValue(status))).build();

		dynamoDbClient.updateItem(request);
	}

	public void delete(String id) {

		DeleteItemRequest request = DeleteItemRequest.builder().tableName(tableName).key(Map.of("id", stringValue(id)))
				.conditionExpression("attribute_exists(id)").build();

		dynamoDbClient.deleteItem(request);
	}

	private Task toTask(Map<String, AttributeValue> item) {

		return new Task(item.get("id").s(), item.get("title").s(), item.get("description").s(), item.get("status").s(),
				java.time.Instant.parse(item.get("createdAt").s()));
	}

	private AttributeValue stringValue(String value) {

		return AttributeValue.builder().s(value).build();
	}

}
