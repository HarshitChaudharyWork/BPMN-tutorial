package com.example.workflow;

import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController {

    @Autowired
    private ProcessEngine processEngine;

    @GetMapping("/test/engine-status")
    public Map<String, Object> getEngineStatus() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Test if engine is running
            String engineName = processEngine.getName();
            result.put("status", "WORKING");
            result.put("engineName", engineName);
            
            // Test database connection
            long processDefCount = processEngine.getRepositoryService()
                    .createProcessDefinitionQuery()
                    .count();
            result.put("processDefinitionCount", processDefCount);
            
            // Get process definitions
            List<ProcessDefinition> processes = processEngine.getRepositoryService()
                    .createProcessDefinitionQuery()
                    .list();
            result.put("processes", processes.stream()
                    .map(p -> p.getKey() + " (v" + p.getVersion() + ")")
                    .toArray());
            
            // Test admin user
            long userCount = processEngine.getIdentityService()
                    .createUserQuery()
                    .count();
            result.put("userCount", userCount);
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/deploy-process")
    public Map<String, Object> deployProcess() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Deploy the advanced process from resources
            processEngine.getRepositoryService()
                    .createDeployment()
                    .addClasspathResource("process.bpmn")
                    .name("Advanced Process Deployment")
                    .deploy();
            
            result.put("status", "DEPLOYED");
            result.put("message", "Advanced process deployed successfully via API!");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/deploy-basic-process")
    public Map<String, Object> deployBasicProcess() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Deploy the basic process from resources
            processEngine.getRepositoryService()
                    .createDeployment()
                    .addClasspathResource("basic-process.bpmn")
                    .name("Basic Process Deployment")
                    .deploy();
            
            result.put("status", "DEPLOYED");
            result.put("message", "Basic process deployed successfully via API!");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/deploy-all-processes")
    public Map<String, Object> deployAllProcesses() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Deploy both processes in a single deployment
            processEngine.getRepositoryService()
                    .createDeployment()
                    .addClasspathResource("process.bpmn")
                    .addClasspathResource("basic-process.bpmn")
                    .name("All Processes Deployment")
                    .deploy();
            
            result.put("status", "DEPLOYED");
            result.put("message", "Both advanced and basic processes deployed successfully!");
            result.put("deployedProcesses", new String[]{"tutorial-process", "basic-process"});
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/start-process")
    public Map<String, Object> startProcess() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Start an advanced process instance (default behavior)
            org.camunda.bpm.engine.runtime.ProcessInstance processInstance = 
                processEngine.getRuntimeService()
                    .startProcessInstanceByKey("tutorial-process");
            
            result.put("status", "STARTED");
            result.put("processInstanceId", processInstance.getId());
            result.put("processDefinitionId", processInstance.getProcessDefinitionId());
            result.put("processType", "advanced");
            result.put("message", "Advanced process instance started successfully!");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/start-basic-process")
    public Map<String, Object> startBasicProcess() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Start a basic process instance
            org.camunda.bpm.engine.runtime.ProcessInstance processInstance = 
                processEngine.getRuntimeService()
                    .startProcessInstanceByKey("basic-process");
            
            result.put("status", "STARTED");
            result.put("processInstanceId", processInstance.getId());
            result.put("processDefinitionId", processInstance.getProcessDefinitionId());
            result.put("processType", "basic");
            result.put("message", "Basic process instance started successfully!");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/start-process/{processType}")
    public Map<String, Object> startSpecificProcess(@org.springframework.web.bind.annotation.PathVariable String processType) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String processKey;
            String description;
            
            switch (processType.toLowerCase()) {
                case "basic":
                    processKey = "basic-process";
                    description = "Basic";
                    break;
                case "advanced":
                    processKey = "tutorial-process";
                    description = "Advanced";
                    break;
                default:
                    result.put("status", "ERROR");
                    result.put("error", "Invalid process type. Use 'basic' or 'advanced'");
                    return result;
            }
            
            // Start the specified process instance
            org.camunda.bpm.engine.runtime.ProcessInstance processInstance = 
                processEngine.getRuntimeService()
                    .startProcessInstanceByKey(processKey);
            
            result.put("status", "STARTED");
            result.put("processInstanceId", processInstance.getId());
            result.put("processDefinitionId", processInstance.getProcessDefinitionId());
            result.put("processType", processType.toLowerCase());
            result.put("message", description + " process instance started successfully!");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }

    @GetMapping("/test/service-task-activity")
    public Map<String, Object> getServiceTaskActivity() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> activities = CheckForReplyDelegate.getRecentActivity();
            
            result.put("status", "SUCCESS");
            result.put("totalActivities", activities.size());
            result.put("recentActivities", activities);
            result.put("message", "📋 Educational Service Task Activity Log");
            result.put("description", "Shows the last 20 service task executions for learning purposes");
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/test/complete-user-tasks")
    public Map<String, Object> completeAllUserTasks() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Find all open user tasks
            List<org.camunda.bpm.engine.task.Task> tasks = processEngine.getTaskService()
                    .createTaskQuery()
                    .list();
            
            if (tasks.isEmpty()) {
                result.put("status", "NO_TASKS");
                result.put("message", "No open user tasks found");
            } else {
                for (org.camunda.bpm.engine.task.Task task : tasks) {
                    processEngine.getTaskService().complete(task.getId());
                }
                
                result.put("status", "COMPLETED");
                result.put("completedTasks", tasks.size());
                result.put("message", "✅ Completed " + tasks.size() + " user task(s) - Service tasks should now execute!");
            }
            
            return result;
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return result;
        }
    }
}
