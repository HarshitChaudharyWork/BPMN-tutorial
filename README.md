# BPMN with Spring Boot Tutorial

**A Complete Guide to Business Process Management with Camunda and Spring Boot**

Welcome to your journey into Business Process Management Notation (BPMN) using Camunda and Spring Boot! This tutorial will take you from zero to running your first automated business process.

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Web Interface Guide](#web-interface-guide)
- [API Interaction](#api-interaction)
- [Troubleshooting](#troubleshooting)
- [Next Steps](#next-steps)

---


## Prerequisites

Before starting, make sure you have:

- **Java 11** (Check: `java --version`)
- **Maven 3.6+** (Check: `mvn -version`)
- **A web browser** (Chrome, Firefox, Safari, etc.)
- **Basic Spring Boot knowledge** (helpful but not required)

---

## Project Structure

```
tutorial/
├── src/main/
│   ├── java/com/example/workflow/
│   │   ├── Application.java           # Spring Boot main class
│   │   └── TestController.java        # REST endpoints for testing
│   └── resources/
│       ├── application.yaml           # Configuration
│       └── process.bpmn              # Our BPMN process definition
├── pom.xml                           # Maven dependencies
└── README.md                         # This guide
```

### Key Files Explained:

#### `application.yaml`
Configures Camunda, database, and Spring Boot settings.

#### `process.bpmn`
Our business process definition - a simple workflow with a user task.

#### `TestController.java`
Provides API endpoints to interact with processes programmatically.

---

## Quick Start

### 1. Clone & Navigate
```bash
# If you don't have the project yet
# download the ZIP and unzip it.
cd tutorial
```

### 2. Run the Application
```bash
mvn -U clean package

mvn spring-boot:run
```

**Expected Output:**
```
  Spring-Boot:  (v2.5.4)
  Camunda BPM: (v7.14.0-ee)
  
Started Application in 2.340 seconds (JVM running for 2.469)
Tomcat started on port(s): 8081 (http) with context path ''
```

### 3. Access the Web Interface
Open your browser and go to: **http://localhost:8081**

**Login Credentials:**
- **Username**: `demo`
- **Password**: `demo`

### 4. Verify Everything Works
Test the API:
```bash
curl http://localhost:8081/test/engine-status
```

Expected response:
```json
{
  "status": "WORKING",
  "processDefinitionCount": 1,
  "userCount": 1
}
```

---

### 5. Interact with the Process via API

##### Check engine status and see deployed processes
```bash
    curl -s http://localhost:8081/test/engine-status | jq .
```

#### Deploy your BPMN process
```bash
  curl -s http://localhost:8081/test/deploy-process | jq .
```

#### Start a new process instance
```bash
  curl -s http://localhost:8081/test/start-process | jq .
  ```

#### Complete all pending user tasks (triggers service task)
```bash
  curl -s http://localhost:8081/test/complete-user-tasks | jq .
  ```

#### View service task activity log (educational logging)
```bash
  curl -s http://localhost:8081/test/service-task-activity | jq .
  ```

## Web Interface Guide

### Camunda Platform Overview

After logging in, you'll see three main applications:

#### 1. **Cockpit** - Process Monitoring
- **Purpose**: Monitor and analyze running processes
- **Use Cases**: 
  - View deployed process definitions
  - Monitor running process instances
  - Analyze process performance
  - Debug process issues

#### 2. **Tasklist** - Task Management
- **Purpose**: Complete user tasks assigned to you
- **Use Cases**:
  - View tasks assigned to you
  - Complete user tasks
  - Start new process instances
  - Claim and delegate tasks

#### 3. **Admin** - User Management
- **Purpose**: Manage users, groups, and permissions
- **Use Cases**:
  - Create users and groups
  - Assign permissions
  - Manage authorizations

### Step-by-Step Walkthrough

#### Starting a Process Instance:

1. **Go to Tasklist**
   ```
   http://localhost:8081 → Click "Tasklist"
   ```

2. **Start a Process**
   - Look for "Start Process" button/section
   - Select "tutorial-process"
   - Click "Start"

3. **Complete the Task**
   - You'll see: **"Say hello to demo"** task
   - Click on the task
   - Review task details
   - Click **"Complete"**
   - Process finished!

#### Monitoring in Cockpit:

1. **Go to Cockpit**
   ```
   http://localhost:8081 → Click "Cockpit"
   ```

2. **View Processes**
   - Click "Processes"
   - Select "tutorial-process"
   - See process diagram with current state highlighted

3. **Claim user tasks**
   - Go to "Process Instances"
   - Go to "User Tasks"
   - Click on the task 
   - Claim and complete it
   - View tasks assigned to you or others
3. **Analyze Instances**
   - View running instances
   - Check completed instances
   - Monitor process performance

---

## API Interaction

Our application provides custom REST endpoints for programmatic interaction:

### Check Engine Status
```bash
curl http://localhost:8081/test/engine-status
```

**Response:**
```json
{
  "status": "WORKING",
  "engineName": "default",
  "processDefinitionCount": 1,
  "userCount": 1,
  "processes": ["tutorial-process (v1)"]
}
```

### Deploy Process (if not auto-deployed)
```bash
curl http://localhost:8081/test/deploy-process
```

**Response:**
```json
{
  "status": "DEPLOYED",
  "message": "Process deployed successfully via API!"
}
```

### Start Process Instance
```bash
curl http://localhost:8081/test/start-process
```

**Response:**
```json
{
  "status": "STARTED",
  "processInstanceId": "abc123-def456-ghi789",
  "processDefinitionId": "tutorial-process:1:xyz789",
  "message": "Process instance started successfully!"
}
```

### Complete Workflow via API + UI
1. Start instance via API (above)
2. Go to Tasklist in browser
3. Complete the "Say hello to demo" task
4. Process automatically completes!

---

## Troubleshooting

### Common Issues & Solutions:

#### Application Won't Start
**Problem**: Port 8080 is already in use
```bash
***************************
APPLICATION FAILED TO START
***************************
Web server failed to start. Port 8080 was already in use.
```

**Solution**: Our app uses port 8081, but check what's using 8080:
```bash
lsof -i :8080
kill <pid>  # if you want to stop the conflicting process
```

#### Login Failed
**Problem**: "Wrong credentials" error

**Solution**: Verify credentials:
- Username: `demo`
- Password: `demo`
- URL: `http://localhost:8081` (note: 8081, not 8080)

#### Database Issues
**Problem**: H2 database corruption errors

**Solution**: Clean restart:
```bash
# Stop the application (Ctrl+C)
rm -f *.mv.db *.trace.db  # Remove database files
mvn clean spring-boot:run  # Restart
```

#### No Processes Visible
**Problem**: Process not deployed

**Solution**: Deploy via API:
```bash
curl http://localhost:8081/test/deploy-process
```

#### Jersey/Jackson Warnings
**Problem**: WADL feature warnings in logs

**Solution**: These are harmless warnings. The application works correctly.

### Configuration Notes:

- **Database**: H2 in-memory database (resets on restart)
- **Port**: 8081 (configured to avoid conflicts)
- **Authentication**: Disabled for development
- **Admin User**: Auto-created (`demo`/`demo`)

---

## Next Steps

### Learning Path:

1. **Understand BPMN Elements**
   - Service Tasks (automated tasks)
   - Gateways (decision points)
   - Sub-processes (nested workflows)
   - Events (timers, messages, errors)

2. **Advanced Features**
   - Process variables and forms
   - External service integration
   - DMN (Decision Model Notation)
   - Multi-instance tasks

3. **Production Considerations**
   - Database configuration (PostgreSQL, MySQL)
   - Security and authentication
   - Monitoring and metrics
   - High availability setup

### Modify This Example:

#### Add a Decision Gateway:
```xml
<bpmn:exclusiveGateway id="Gateway_1">
  <bpmn:incoming>SequenceFlow_1</bpmn:incoming>
  <bpmn:outgoing>SequenceFlow_yes</bpmn:outgoing>
  <bpmn:outgoing>SequenceFlow_no</bpmn:outgoing>
</bpmn:exclusiveGateway>
```

#### Add Process Variables:
```java
Map<String, Object> variables = new HashMap<>();
variables.put("userName", "demo");
variables.put("priority", "high");

runtimeService.startProcessInstanceByKey("tutorial-process", variables);
```

#### Create a Service Task:
```xml
<bpmn:serviceTask id="ServiceTask_1" 
                  name="Send Email" 
                  camunda:delegateExpression="#{emailService}">
  <bpmn:incoming>SequenceFlow_1</bpmn:incoming>
  <bpmn:outgoing>SequenceFlow_2</bpmn:outgoing>
</bpmn:serviceTask>
```

### Additional Resources:

- **Camunda Docs**: [docs.camunda.org](https://docs.camunda.org)
- **BPMN Tutorial**: [camunda.com/bpmn](https://camunda.com/bpmn)
- **Spring Boot**: [spring.io/projects/spring-boot](https://spring.io/projects/spring-boot)
- **BPMN Best Practices**: [camunda.com/best-practices](https://camunda.com/best-practices)

---

## Congratulations!

You've successfully:
- Set up a complete BPMN + Spring Boot application
- Deployed and executed your first business process
- Learned to use Camunda's web interfaces
- Interacted with processes via REST API
- Understood core BPMN concepts

### What's Next?

Now that you understand the basics, try:
1. **Modify the BPMN diagram** - Add more tasks or gateways
2. **Create process forms** - Add input fields for user tasks
3. **Integrate external services** - Call REST APIs from service tasks
4. **Add business rules** - Use DMN for decision automation

**Happy Process Modeling!**

---

## Support

If you encounter issues:
1. Check the [Troubleshooting](#troubleshooting) section
2. Review application logs in the terminal
3. Verify all prerequisites are installed
4. Try the API endpoints to isolate issues

Remember: The best way to learn BPMN is by doing. Start with simple processes and gradually add complexity!
