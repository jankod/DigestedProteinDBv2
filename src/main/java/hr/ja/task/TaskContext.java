package hr.ja.task;

import lombok.Getter;

import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public class TaskContext {

    private final Long taskExecutionId;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    public TaskContext(Long taskExecutionId) {
        this.taskExecutionId = taskExecutionId;
    }

    public boolean isCancelled() {
        return cancelled.get();
    }

    public void markCancelled() {
        cancelled.set(true);
    }
}
