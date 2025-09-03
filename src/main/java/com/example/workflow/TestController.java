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
            // Deploy the process from resources
            processEngine.getRepositoryService()
                    .createDeployment()
                    .addClasspathResource("process.bpmn")
                    .name("Test Process Deployment")
                    .deploy();
            
            result.put("status", "DEPLOYED");
            result.put("message", "Process deployed successfully via API!");
            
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
            // Start a process instance
            org.camunda.bpm.engine.runtime.ProcessInstance processInstance = 
                processEngine.getRuntimeService()
                    .startProcessInstanceByKey("tutorial-process");
            
            result.put("status", "STARTED");
            result.put("processInstanceId", processInstance.getId());
            result.put("processDefinitionId", processInstance.getProcessDefinitionId());
            result.put("message", "Process instance started successfully!");
            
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
