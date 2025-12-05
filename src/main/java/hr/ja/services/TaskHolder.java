package hr.ja.services;

import hr.ja.model.TaskExecution;
import hr.ja.task.TaskContext;
import lombok.Data;

import java.util.concurrent.Future;

@Data
public class TaskHolder {
    private TaskExecution taskExecution;
    private Future<?> future;
    private TaskContext context;
}
