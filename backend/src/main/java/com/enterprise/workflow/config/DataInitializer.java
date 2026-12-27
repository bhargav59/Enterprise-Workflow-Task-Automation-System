package com.enterprise.workflow.config;

import com.enterprise.workflow.entity.Notification;
import com.enterprise.workflow.entity.Project;
import com.enterprise.workflow.entity.Task;
import com.enterprise.workflow.entity.User;
import com.enterprise.workflow.entity.Workflow;
import com.enterprise.workflow.repository.NotificationRepository;
import com.enterprise.workflow.repository.ProjectRepository;
import com.enterprise.workflow.repository.TaskRepository;
import com.enterprise.workflow.repository.UserRepository;
import com.enterprise.workflow.repository.WorkflowRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
@Profile("dev")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDemoData(
            UserRepository userRepo,
            ProjectRepository projectRepo,
            TaskRepository taskRepo,
            WorkflowRepository workflowRepo,
            NotificationRepository notificationRepo,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepo.count() > 0) {
                return;
            }

            User admin = new User();
            admin.setName("Bhargav Saha");
            admin.setEmail("admin@demo.local");
            admin.setPassword(passwordEncoder.encode("Demo1234!"));
            admin.setRole(User.Role.ADMIN);
            admin = userRepo.save(admin);

            User manager = new User();
            manager.setName("Priya Nair");
            manager.setEmail("manager@demo.local");
            manager.setPassword(passwordEncoder.encode("Demo1234!"));
            manager.setRole(User.Role.MANAGER);
            manager = userRepo.save(manager);

            User dev = new User();
            dev.setName("Rohan Patel");
            dev.setEmail("dev@demo.local");
            dev.setPassword(passwordEncoder.encode("Demo1234!"));
            dev.setRole(User.Role.EMPLOYEE);
            dev = userRepo.save(dev);

            Project billing = new Project();
            billing.setName("Billing API Migration");
            billing.setDescription("Move legacy invoice jobs to event-driven REST endpoints with PostgreSQL audit logs.");
            billing.setCreatedBy(admin);
            billing = projectRepo.save(billing);

            Project portal = new Project();
            portal.setName("Client Onboarding Portal");
            portal.setDescription("Automated role-based intake flow with webhook notifications and SLA alerts.");
            portal.setCreatedBy(manager);
            portal = projectRepo.save(portal);

            LocalDate today = LocalDate.now();

            saveTask(taskRepo, "Configure JWT refresh & RBAC guards", "Lock admin and manager routes with stateless role checks.", Task.TaskStatus.DONE, today.minusDays(2), billing, admin);
            saveTask(taskRepo, "Write invoice webhook retry queue", "Exponential backoff for failed partner callbacks.", Task.TaskStatus.IN_PROGRESS, today.plusDays(3), billing, dev);
            saveTask(taskRepo, "Benchmark PostgreSQL task indexes", "Verify composite index on (project_id, status, deadline).", Task.TaskStatus.TODO, today.plusDays(6), billing, admin);
            saveTask(taskRepo, "Fix legacy CSV export timeout", "Stream rows instead of loading full result set in memory.", Task.TaskStatus.OVERDUE, today.minusDays(3), billing, dev);
            saveTask(taskRepo, "Build onboarding approval rules", "Trigger notifications when intake tasks move to DONE.", Task.TaskStatus.DONE, today.minusDays(1), portal, manager);
            saveTask(taskRepo, "Add SLA escalation notification", "Flag overdue client approvals automatically.", Task.TaskStatus.IN_PROGRESS, today.plusDays(2), portal, manager);

            Workflow w1 = new Workflow();
            w1.setName("Notify on Completion");
            w1.setCondition("STATUS=DONE");
            w1.setAction("NOTIFY_ASSIGNEE");
            w1.setEnabled(true);
            workflowRepo.save(w1);

            Workflow w2 = new Workflow();
            w2.setName("Alert on Active Work");
            w2.setCondition("STATUS=IN_PROGRESS");
            w2.setAction("NOTIFY_ASSIGNEE");
            w2.setEnabled(true);
            workflowRepo.save(w2);

            Workflow w3 = new Workflow();
            w3.setName("Auto-Flag Overdue SLA");
            w3.setCondition("OVERDUE");
            w3.setAction("MARK_OVERDUE_AND_NOTIFY");
            w3.setEnabled(true);
            workflowRepo.save(w3);

            Notification n1 = new Notification();
            n1.setUser(admin);
            n1.setMessage("Workflow triggered for task: Configure JWT refresh & RBAC guards");
            notificationRepo.save(n1);

            Notification n2 = new Notification();
            n2.setUser(admin);
            n2.setMessage("SLA warning: Fix legacy CSV export timeout is 3 days past deadline");
            notificationRepo.save(n2);
        };
    }

    private void saveTask(
            TaskRepository repo,
            String title,
            String description,
            Task.TaskStatus status,
            LocalDate deadline,
            Project project,
            User assignee
    ) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setDeadline(deadline);
        task.setProject(project);
        task.setAssignedTo(assignee);
        repo.save(task);
    }
}
