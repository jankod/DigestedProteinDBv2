package hr.ja.bio.task;

import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskResult;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;


@Slf4j
public class CreateDatabaseTask implements Task {

    @Override
    public TaskResult submitTask(TaskContext context) {

        log.debug("Create database task");
        try {
            Thread.sleep(Duration.ofSeconds(10));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return TaskResult.ok("Database created");
    }
}
