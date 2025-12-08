package hr.ja.task;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public class TaskContext {

    private final Long taskExecutionId;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private volatile TaskListener listener;

    //private final List<String> logs = new ArrayList<>();

    public TaskContext(Long taskExecutionId) {
        this.taskExecutionId = taskExecutionId;
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public void markCancelled() {
        cancelled.set(true);
    }

    public void checkCancelled() {
        if (cancelled.get() || Thread.currentThread().isInterrupted()) {
            throw new TaskCancelledException("Cancelled: " + taskExecutionId);
        }
    }

    public void addLog(String message) {
       // logs.add(message);
        listener.addLog(taskExecutionId, message);
    }

    public void updateProgress(String message, int percent) {
        listener.onUpdate(taskExecutionId, message, percent);
    }

}
