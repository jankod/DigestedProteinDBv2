package hr.ja.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TaskResult {

    private boolean success;
    private String message;

    public static TaskResult ok(String msssage) {
        return new TaskResult(true, msssage);
    }
}
