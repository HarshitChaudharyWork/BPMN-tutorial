# BPMN with Spring Boot Tutorial

**A Complete Guide to Business Process Management with Camunda and Spring Boot**

Welcome to your journey into Business Process Management Notation (BPMN) using Camunda and Spring Boot! This tutorial will take you from zero to running your first automated business process.

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Multiple Process Types](#multiple-process-types)
- [Web Interface Guide](#web-interface-guide)
- [API Interaction](#api-interaction)
- [Troubleshooting](#troubleshooting)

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
│   │   ├── CheckForReplyDelegate.java # Service task implementation
│   │   └── TestController.java        # REST endpoints for testing
│   └── resources/
│       ├── application.yaml           # Configuration
│       ├── basic-process.bpmn         # Simple BPMN process definition
│       └── process.bpmn              # Advanced BPMN process definition
├── pom.xml                           # Maven dependencies
└── README.md                         # This guide
```

### Key Files Explained:

#### `application.yaml`
Configures Camunda, database, and Spring Boot settings.

#### `basic-process.bpmn`
A simple BPMN process with just three elements: Start Event → User Task → End Event. Perfect for learning basic BPMN concepts.

#### `process.bpmn`
An advanced BPMN process featuring user tasks, service tasks, exclusive gateways, and conditional routing. Demonstrates complex workflow logic.

#### `CheckForReplyDelegate.java`
Service task implementation that simulates external service calls and demonstrates process variable handling in the advanced workflow.

#### `TestController.java`
Provides comprehensive REST API endpoints to deploy, start, and manage both basic and advanced processes programmatically.

---

## Multiple Process Types

This tutorial includes two BPMN processes to support different learning objectives:

### Basic Process (`basic-process`)

**Structure:** Start → User Task → End

**Purpose:** Ideal for BPMN beginners to understand fundamental workflow concepts.

**Components:**
- **Start Event**: Initiates the process
- **User Task**: "Complete Simple Task" - requires manual completion
- **End Event**: Terminates the process

**Execution Time:** Near-instantaneous
**Complexity Level:** Beginner

### Advanced Process (`tutorial-process`)

**Structure:** Start → User Task → Service Task → Exclusive Gateway → End

**Purpose:** Demonstrates complex BPMN patterns including automated tasks and conditional routing.

**Components:**
- **Start Event**: Initiates the process
- **User Task**: "Say hello to demo" - requires manual completion
- **Service Task**: "Check for reply" - automated execution via CheckForReplyDelegate
- **Exclusive Gateway**: "Did he reply?" - routes based on process variable
- **End Events**: Two possible termination points based on gateway decision

**Process Variables:** Uses `replied` boolean variable for gateway routing
**Execution Time:** ~200ms (includes simulated service call delay)
**Complexity Level:** Intermediate

### Choosing the Right Process

- **Start with Basic Process** if you're new to BPMN or want to understand core concepts
- **Use Advanced Process** to learn service integration, gateways, and process variables
- **Deploy Both** to compare simple vs. complex workflow patterns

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

### 5. Interact with Processes via API

#### Check engine status and see deployed processes
```bash
curl -s http://localhost:8081/test/engine-status | jq .
```

#### Deploy both BPMN processes
```bash
curl -s http://localhost:8081/test/deploy-all-processes | jq .
```

#### Start a basic process instance
```bash
curl -s http://localhost:8081/test/start-basic-process | jq .
```

#### Start an advanced process instance
```bash
curl -s http://localhost:8081/test/start-process/advanced | jq .
```

#### Complete all pending user tasks
```bash
curl -s http://localhost:8081/test/complete-user-tasks | jq .
```

#### View service task activity log (advanced process only)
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
   - Choose either "basic-process" or "tutorial-process"
   - Click "Start"

3. **Complete the Task**
   - **Basic Process**: You'll see "Complete Simple Task" 
   - **Advanced Process**: You'll see "Say hello to demo" task
   - Click on the task
   - Review task details
   - Click **"Complete"**
   - Process execution continues (advanced process triggers service task)

#### Monitoring in Cockpit:

1. **Go to Cockpit**
   ```
   http://localhost:8081 → Click "Cockpit"
   ```

2. **View Processes**
   - Click "Processes"
   - Select either "basic-process" or "tutorial-process" 
   - See process diagram with current state highlighted
   - Compare simple vs. complex workflow structures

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

Our application provides comprehensive REST endpoints for managing multiple BPMN processes:

### Engine Management

#### Check Engine Status
```bash
curl http://localhost:8081/test/engine-status
```

**Response:**
```json
{
  "status": "WORKING",
  "engineName": "default",
  "processDefinitionCount": 2,
  "userCount": 1,
  "processes": ["basic-process (v1)", "tutorial-process (v1)"]
}
```

### Process Deployment

#### Deploy All Processes
```bash
curl http://localhost:8081/test/deploy-all-processes
```

**Response:**
```json
{
  "status": "DEPLOYED",
  "message": "Both advanced and basic processes deployed successfully!",
  "deployedProcesses": ["tutorial-process", "basic-process"]
}
```

#### Deploy Basic Process Only
```bash
curl http://localhost:8081/test/deploy-basic-process
```

#### Deploy Advanced Process Only
```bash
curl http://localhost:8081/test/deploy-process
```

### Process Instance Management

#### Start Basic Process
```bash
# Method 1: Direct endpoint
curl http://localhost:8081/test/start-basic-process

# Method 2: Parameterized endpoint
curl http://localhost:8081/test/start-process/basic
```

**Response:**
```json
{
  "status": "STARTED",
  "processInstanceId": "abc123-def456-ghi789",
  "processDefinitionId": "basic-process:1:xyz789",
  "processType": "basic",
  "message": "Basic process instance started successfully!"
}
```

#### Start Advanced Process
```bash
# Method 1: Default endpoint (backwards compatible)
curl http://localhost:8081/test/start-process

# Method 2: Parameterized endpoint
curl http://localhost:8081/test/start-process/advanced
```

**Response:**
```json
{
  "status": "STARTED",
  "processInstanceId": "def456-ghi789-jkl012",
  "processDefinitionId": "tutorial-process:1:mno345",
  "processType": "advanced",
  "message": "Advanced process instance started successfully!"
}
```

### Task Management

#### Complete All User Tasks
```bash
curl http://localhost:8081/test/complete-user-tasks
```

**Response:**
```json
{
  "status": "COMPLETED",
  "completedTasks": 2,
  "message": "Completed 2 user task(s) - Service tasks should now execute!"
}
```

### Monitoring and Logging

#### View Service Task Activity (Advanced Process Only)
```bash
curl http://localhost:8081/test/service-task-activity
```

**Response:**
```json
{
  "status": "SUCCESS",
  "totalActivities": 6,
  "message": "Educational Service Task Activity Log",
  "recentActivities": [
    "[17:09:23] SERVICE TASK STARTED for process instance: ...",
    "[17:09:23] Simulating external service call...",
    "[17:09:24] External service call completed. User replied: false",
    "[17:09:24] Setting process variable 'replied' = false",
    "[17:09:24] Next: Gateway will choose 'Just leave' path",
    "[17:09:24] SERVICE TASK COMPLETED successfully!"
  ]
}
```

### Complete Workflow Examples

#### Basic Process End-to-End
```bash
# Deploy and start
curl http://localhost:8081/test/deploy-all-processes
curl http://localhost:8081/test/start-basic-process

# Complete user task
curl http://localhost:8081/test/complete-user-tasks

# Verify completion
curl http://localhost:8081/test/engine-status
```

#### Advanced Process End-to-End
```bash
# Deploy and start
curl http://localhost:8081/test/deploy-all-processes  
curl http://localhost:8081/test/start-process/advanced

# Complete user task (triggers service task and gateway)
curl http://localhost:8081/test/complete-user-tasks

# Monitor service task execution
curl http://localhost:8081/test/service-task-activity
```

#### Run Both Processes Simultaneously
```bash
# Deploy both processes
curl http://localhost:8081/test/deploy-all-processes

# Start both process types
curl http://localhost:8081/test/start-basic-process
curl http://localhost:8081/test/start-process/advanced

# Complete all user tasks
curl http://localhost:8081/test/complete-user-tasks

# Check results
curl http://localhost:8081/test/service-task-activity
```

### API Endpoint Reference

| Endpoint | Method | Purpose | Process Type |
|----------|--------|---------|-------------|
| `/test/engine-status` | GET | Check engine health and deployed processes | Both |
| `/test/deploy-all-processes` | GET | Deploy both BPMN files | Both |
| `/test/deploy-basic-process` | GET | Deploy basic process only | Basic |
| `/test/deploy-process` | GET | Deploy advanced process only | Advanced |
| `/test/start-basic-process` | GET | Start basic process instance | Basic |
| `/test/start-process/basic` | GET | Start basic process (alternative) | Basic |
| `/test/start-process/advanced` | GET | Start advanced process instance | Advanced |
| `/test/start-process` | GET | Start advanced process (default) | Advanced |
| `/test/complete-user-tasks` | GET | Complete all pending user tasks | Both |
| `/test/service-task-activity` | GET | View service task execution logs | Advanced |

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
**Problem**: Processes not deployed

**Solution**: Deploy via API:
```bash
# Deploy both processes
curl http://localhost:8081/test/deploy-all-processes

# Or deploy individually
curl http://localhost:8081/test/deploy-basic-process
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

1. **Start with Basic Process**
   - Understand fundamental BPMN elements (Start, User Task, End)
   - Practice deploying and executing simple workflows
   - Use Tasklist to complete user tasks manually

2. **Progress to Advanced Process**
   - Learn service task implementation and execution
   - Understand exclusive gateways and conditional routing
   - Work with process variables and decision logic
   - Monitor service task activity and logging

3. **Master BPMN Elements**
   - Service Tasks (automated tasks)
   - Gateways (decision points)  
   - Sub-processes (nested workflows)
   - Events (timers, messages, errors)

4. **Advanced Features**
   - Process variables and forms
   - External service integration
   - DMN (Decision Model Notation)
   - Multi-instance tasks

5. **Production Considerations**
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
- Deployed and executed multiple business processes
- Learned to use Camunda's web interfaces
- Interacted with processes via comprehensive REST APIs
- Understood both basic and advanced BPMN concepts
- Implemented service tasks, gateways, and process variables


---

## Support

If you encounter issues:
1. Check the [Troubleshooting](#troubleshooting) section
2. Review application logs in the terminal
3. Verify all prerequisites are installed
4. Try the API endpoints to isolate issues

Remember: The best way to learn BPMN is by doing. Start with simple processes and gradually add complexity!
