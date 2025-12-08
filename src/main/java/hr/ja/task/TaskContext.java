package hr.ja.task;

import lombok.Getter;

import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public class TaskContext {

    private final Long taskExecutionId;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private volatile TaskListener listener;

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
        listener.onAddLog(taskExecutionId, message);
    }

    public void updateProgress(String message, int percent) {
        listener.onUpdateProgress(taskExecutionId, message, percent);
    }

}
