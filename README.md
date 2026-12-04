# Spring Boot Serverless Task Manager

A simple serverless REST API built using Spring Boot, AWS Lambda,
Amazon API Gateway, Amazon DynamoDB, and AWS CloudFormation.

The project demonstrates how a conventional Spring Boot REST application
can run on AWS Lambda without maintaining application servers or
managing infrastructure manually.

Infrastructure provisioning and application deployment are automated
using CloudFormation and GitHub Actions.

---

## 1. Project Overview

The Serverless Task Manager provides basic task management capabilities.

Users can:

- Create tasks
- Retrieve all tasks
- Retrieve a task by ID
- Update task status
- Delete tasks

Each task contains:

- Unique task ID
- Title
- Description
- Status
- Creation timestamp

Task information is persisted in Amazon DynamoDB.

The application is implemented as one Spring Boot application and
deployed as a single AWS Lambda function.

There are no microservices or independently deployed Spring Boot services.

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5 | Application framework |
| Spring MVC | REST API development |
| AWS Serverless Java Container | Spring Boot and Lambda integration |
| AWS Lambda | Serverless compute |
| Amazon API Gateway | HTTP API exposure |
| Amazon DynamoDB | NoSQL persistence |
| AWS SDK for Java 2.x | DynamoDB communication |
| AWS CloudFormation | Infrastructure as Code |
| AWS SAM Transform | Simplified serverless resource definitions |
| Maven | Build and dependency management |
| GitHub Actions | CI/CD automation |
| Amazon S3 | Lambda deployment artifact storage |

---

## 3. Architecture

```text
                 DEVELOPER
                     |
                     |
                GitHub Push
                     |
                     v
              GitHub Repository
                     |
                     v
              GitHub Actions
                     |
                Maven Build
                     |
                Unit Testing
                     |
                Package JAR
                     |
                     v
             Configure AWS Keys
                     |
                     v
                Amazon S3
               Deployment JAR
                     |
                     v
              AWS CloudFormation
                     |
          +----------+-----------+
          |          |           |
          v          v           v
      API Gateway  Lambda     DynamoDB
          |          |           ^
          |          |           |
          +--------->|           |
                     |           |
                     v           |
             Spring Boot API     |
                     |           |
                     v           |
               Task Service      |
                     |           |
                     v           |
              Task Repository ---+
```

### Application Request Flow

1. A client sends an HTTP request to API Gateway.
2. API Gateway forwards the request to AWS Lambda.
3. Lambda invokes the Spring Serverless Java Container handler.
4. The handler initializes or reuses the Spring Boot application context.
5. Spring MVC routes the request to the appropriate REST controller.
6. The controller invokes the service layer.
7. The service layer invokes the repository.
8. The repository communicates with DynamoDB.
9. The response is returned through API Gateway to the client.

### Deployment Flow

1. Developer pushes code to the main branch.
2. GitHub Actions checks out the repository.
3. Java 21 is configured.
4. Maven builds the application and runs tests.
5. The Lambda-compatible JAR is generated.
6. GitHub Actions authenticates with AWS using repository secrets.
7. An S3 artifact bucket is created if necessary.
8. The JAR is uploaded to S3.
9. CloudFormation provisions or updates the AWS infrastructure.
10. Lambda is deployed with the latest application package.
11. API Gateway exposes the application endpoints.

---

## 4. AWS Resources

CloudFormation provisions the following resources.

### AWS Lambda

Runs the Spring Boot application.

Configuration:

- Runtime: Java 21
- Memory: 1024 MB
- Timeout: 30 seconds
- Handler: SpringDelegatingLambdaContainerHandler

### Amazon API Gateway

Exposes the application through HTTP endpoints.

The API uses Lambda proxy integration and forwards requests to
the same Lambda function.

### Amazon DynamoDB

Stores task information.

Table name:

`serverless-tasks-dev`

Partition key:

`id` (String)

Billing mode:

`PAY_PER_REQUEST`

### IAM Execution Role

The Lambda execution role grants:

- CloudWatch Logs access
- DynamoDB PutItem
- DynamoDB GetItem
- DynamoDB Scan
- DynamoDB UpdateItem
- DynamoDB DeleteItem

The application does not contain AWS credentials.

Lambda obtains temporary credentials through its execution role.

### Amazon S3

Stores the Lambda deployment JAR.

The GitHub Actions workflow creates an account-specific artifact
bucket and uploads the versioned deployment package.

---

## 5. Project Structure

```text
spring-boot-serverless-task-manager/
│
├── .github/
│   └── workflows/
│       └── deploy.yml
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/portfolio/taskmanager/
│   │   │       ├── TaskManagerApplication.java
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│           └── com/portfolio/taskmanager/
│
├── infrastructure/
│   └── template.yaml
│
├── .gitignore
├── pom.xml
└── README.md
```

---

## 6. REST API Endpoints

Base URL:

The API Gateway URL is generated by CloudFormation and displayed
in the GitHub Actions workflow summary.

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | /tasks | Create a task |
| GET | /tasks | Retrieve all tasks |
| GET | /tasks/{id} | Retrieve a task |
| PUT | /tasks/{id} | Update task status |
| DELETE | /tasks/{id} | Delete a task |

### Create Task

Request:

`POST /tasks`

```json
{
  "title": "Learn AWS Lambda",
  "description": "Build a serverless application"
}
```

Response:

HTTP 201 Created

### Retrieve All Tasks

Request:

`GET /tasks`

Response:

HTTP 200 OK

### Retrieve Task

Request:

`GET /tasks/{id}`

Response:

HTTP 200 OK

If the task does not exist:

HTTP 404 Not Found

### Update Task

Request:

`PUT /tasks/{id}`

```json
{
  "status": "COMPLETED"
}
```

Response:

HTTP 200 OK

### Delete Task

Request:

`DELETE /tasks/{id}`

Response:

HTTP 204 No Content

---

## 7. Build and Run Locally

### Prerequisites

- JDK 21
- Maven 3.9+
- AWS CLI
- AWS account

### Configure AWS credentials

Configure your local AWS CLI credentials:

```bash
aws configure
```

Set the AWS region to:

`ap-south-1`

The local application uses the AWS SDK default credential provider
chain to access DynamoDB.

### Build the application

```bash
mvn clean verify
```

### Run the application

```bash
mvn spring-boot:run
```

The application starts at:

`http://localhost:8080`

A DynamoDB table must already exist in the configured AWS account
and region before using the application.

---

## 8. AWS Deployment

Deployment is automated using GitHub Actions.

### Configure GitHub Secrets

Navigate to:

Settings → Secrets and variables → Actions

Create these repository secrets:

| Secret | Description |
|---|---|
| AWS_ACCESS_KEY_ID | AWS IAM access key |
| AWS_SECRET_ACCESS_KEY | AWS IAM secret access key |

The IAM user must have the necessary deployment permissions.

### Trigger Deployment

Push changes to the main branch.

```bash
git add .
git commit -m "Deploy serverless task manager"
git push origin main
```

GitHub Actions automatically:

1. Builds the application.
2. Runs tests.
3. Generates the Lambda deployment JAR.
4. Authenticates with AWS.
5. Uploads the JAR to S3.
6. Deploys CloudFormation.
7. Displays deployment outputs.

Deployment can also be triggered manually using the GitHub
Actions workflow_dispatch option.

### Deployment Artifact

The AWS-specific application package is:

`target/task-manager-aws.jar`

This is the package uploaded to S3 and deployed to Lambda.

---

## 9. Infrastructure as Code

The CloudFormation template is located at:

`infrastructure/template.yaml`

It defines:

- DynamoDB table
- Lambda execution role
- IAM permissions
- Lambda function
- API Gateway
- API Gateway Lambda integration

The AWS SAM transform is used to simplify Lambda and API Gateway
resource definitions.

The template supports `dev` and `prod` environment names.

---

## 10. Security

The project demonstrates separation of deployment and runtime
permissions.

### Deployment Security

GitHub Actions uses AWS access and secret keys stored in GitHub
repository secrets.

The credentials are not stored in source code.

### Runtime Security

Lambda uses an IAM execution role to access DynamoDB.

The application does not receive or store AWS access keys.

The IAM policy follows the principle of least privilege for
the DynamoDB table operations.

### Additional Production Considerations

This demonstration API does not implement user authentication.

For production usage, consider:

- Amazon Cognito or JWT-based authentication
- API Gateway throttling
- AWS WAF
- CloudWatch alarms
- Structured application logging
- DynamoDB pagination
- Restricted deployment permissions
- GitHub OIDC instead of long-lived access keys

---

## 11. Cost Considerations

The project uses serverless AWS services.

The main resources are:

- AWS Lambda
- Amazon API Gateway
- Amazon DynamoDB
- Amazon S3
- CloudWatch Logs

DynamoDB uses on-demand billing.

Lambda charges depend on invocation count, execution duration,
and configured memory.

API Gateway and other services have their own pricing.

The actual cost depends on usage, region, and applicable free-tier
eligibility. This is not a guaranteed zero-cost deployment.

Remember to delete the stack when the project is no longer needed.

---

## 12. Delete AWS Infrastructure

To remove the resources created by CloudFormation:

```bash
aws cloudformation delete-stack \
  --stack-name serverless-task-manager \
  --region ap-south-1
```

Wait for stack deletion:

```bash
aws cloudformation wait stack-delete-complete \
  --stack-name serverless-task-manager \
  --region ap-south-1
```

The deployment artifact bucket is managed separately and is not
deleted with the CloudFormation stack.

After the stack is deleted, empty the bucket and delete it:

```bash
aws s3 rm s3://YOUR_ARTIFACT_BUCKET --recursive

aws s3 rb s3://YOUR_ARTIFACT_BUCKET
```

If bucket versioning is enabled, delete its object versions and
delete markers before removing the bucket.
