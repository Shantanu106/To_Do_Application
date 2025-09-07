package com.app.todoapp.service;

import com.app.todoapp.model.Task;
import com.app.todoapp.reposistory.TaskRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepo taskRepo;

    public TaskService(TaskRepo taskRepo) {
        this.taskRepo = taskRepo;
    }

    public List<Task> getAllTasks() {
        return taskRepo.findAll();
    }

    public void createTask(String title) {
        Task task= new Task();
        task.setTitle(title);
        task.setCompleted(false);
        taskRepo.save(task);
    }

    public void deleteTask(Long id) {
        taskRepo.deleteById(id);
    }

    public Task toggleTask(Long id) {
        Task task = taskRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid task id: " + id));
        task.setCompleted(!task.isCompleted());
        return taskRepo.save(task); // return updated task
    }
    // Fetch a task by id
    public Task getTaskById(Long id) {
        return taskRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid task id: " + id));
    }

    // Save task (used for create or update)
    public Task saveTask(Task task) {
        return taskRepo.save(task);
    }


}

