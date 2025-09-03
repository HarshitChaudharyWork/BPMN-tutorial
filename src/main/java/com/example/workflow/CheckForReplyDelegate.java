package com.example.workflow;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

@Component("checkForReplyDelegate") // This is the name you'll use in the BPMN model
public class CheckForReplyDelegate implements JavaDelegate {

    // 📊 Educational Activity Log - Static list to track service task executions
    private static final List<String> activityLog = new ArrayList<>();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    // 📋 Method to get recent activity (for educational viewing)
    public static List<String> getRecentActivity() {
        return new ArrayList<>(activityLog); // Return copy to avoid modification
    }
    
    private static void logActivity(String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logEntry = String.format("[%s] %s", timestamp, message);
        
        // Add to our activity log
        activityLog.add(logEntry);
        
        // Keep only last 20 entries to prevent memory issues
        if (activityLog.size() > 20) {
            activityLog.remove(0);
        }
        
        // Also print to console for immediate visibility
        System.out.println("🔧 SERVICE TASK: " + logEntry);
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String processInstanceId = execution.getProcessInstanceId();
        
        // 📋 Enhanced Educational Logging
        logActivity("🚀 SERVICE TASK STARTED for process instance: " + processInstanceId);
        logActivity("⏳ Simulating external service call (checking for user reply)...");
        
        // 🎭 MINIMAL DELAY FOR TOKEN VISIBILITY
        Thread.sleep(200); // Tiny delay just to see token movement!

        // --- THIS IS WHERE YOUR REAL LOGIC GOES ---
        // For this example, we'll just simulate the check.
        // In a real application, you would:
        // 1. Get a business key or ID from the process (e.g., emailId).
        // 2. Call an external service or query a database to check for a reply.
        // 3. Set the variable based on the real result.

        boolean hasReplied = false; // DEMO: Always return true to see "Give 5 bucks" path
        // boolean hasReplied = new Random().nextBoolean(); // Original: 50/50 chance

        // 📊 Log the decision-making process
        logActivity("🔍 External service call completed. User replied: " + hasReplied);
        logActivity("🧠 Setting process variable 'replied' = " + hasReplied);
        logActivity(hasReplied ? "💰 Next: Gateway will choose 'Give 5 bucks' path" : "🚶 Next: Gateway will choose 'Just leave' path");

        // --- Set the process variable for the gateway ---
        // The name "replied" must match the variable name in your gateway condition.
        execution.setVariable("replied", hasReplied);
        
        logActivity("✅ SERVICE TASK COMPLETED successfully!");
    }
}