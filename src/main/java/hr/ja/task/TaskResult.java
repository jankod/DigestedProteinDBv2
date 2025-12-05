package hr.ja.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TaskResult {

    private boolean success;
    private String message;

    public static TaskResult ok(String message) {
        return new TaskResult(true, message);
    }

    public static TaskResult failed(String message) {
        return new TaskResult(false, message);
    }
}
