package com.app.todoapp.controller;

import com.app.todoapp.model.Task;
import com.app.todoapp.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String getTasks(Model model, HttpSession session) {
        List<Task> tasks = taskService.getAllTasks();
        model.addAttribute("tasks", tasks);

        // Challenge Timer
        LocalDateTime endTime = (LocalDateTime) session.getAttribute("challengeEndTime");
        long remainingSeconds = 0;
        if (endTime != null) {
            remainingSeconds = java.time.Duration.between(LocalDateTime.now(), endTime).getSeconds();
            if (remainingSeconds < 0) remainingSeconds = 0;
        }

        long hours = remainingSeconds / 3600;
        long minutes = (remainingSeconds % 3600) / 60;
        long seconds = remainingSeconds % 60;

        model.addAttribute("hours", hours);
        model.addAttribute("minutes", minutes);
        model.addAttribute("seconds", seconds);

        // Task progress
        long doneTasks = tasks.stream().filter(Task::isCompleted).count();
        model.addAttribute("doneTasks", doneTasks);
        model.addAttribute("totalTasks", tasks.size());

        // Show rating if challenge over or all tasks done
        Boolean ratingShown = (Boolean) session.getAttribute("ratingShown");
        if ((remainingSeconds == 0 || (tasks.size() > 0 && doneTasks == tasks.size()))
                && tasks.size() > 0
                && (ratingShown == null || !ratingShown)) {

            String rating;
            if (doneTasks >= 10) rating = "🌟🌟🌟 Excellent!";
            else if (doneTasks >= 5) rating = "🌟🌟 Good job!";
            else if (doneTasks >= 1) rating = "🌟 Keep going!";
            else rating = "😴 No tasks completed.";

            String prefix = (doneTasks == tasks.size()) ? "🎉 All tasks completed! " : "⏰ Challenge Over! ";
            model.addAttribute("ratingMessage", prefix + "Final Score: " + doneTasks + " → " + rating);

            session.removeAttribute("challengeEndTime"); // stop timer
            session.setAttribute("ratingShown", true);
        }

        return "tasks";
    }

    @PostMapping("/")
    public String createTask(@RequestParam String title) {
        taskService.createTask(title);
        return "redirect:/";
    }

    @PostMapping("/toggle/{id}")
    public String toggleTasks(@PathVariable Long id) {
        taskService.toggleTask(id);
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteTasks(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/";
    }

    @PostMapping("/start-challenge")
    public String startChallenge(HttpSession session) {
        session.setAttribute("challengeEndTime", LocalDateTime.now().plusHours(24));
        session.removeAttribute("ratingShown");
        return "redirect:/";
    }
    @PostMapping("/update/{id}")
    public String updateTask(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam(required = false) boolean completed) {

        Task task = taskService.getTaskById(id);  // fetch task from DB
        task.setTitle(title);                     // update title
        task.setCompleted(completed);             // update status
        taskService.saveTask(task);               // save back to DB

        return "redirect:/";  // go back to main page
    }


}
