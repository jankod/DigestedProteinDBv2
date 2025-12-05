package hr.ja.bio.task;

import hr.ja.bio.CreateDatabaseTaskParams;
import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskResult;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;


@Slf4j
public class CreateDatabaseTask implements Task<CreateDatabaseTaskParams> {

    @Override
    public TaskResult submitTask(TaskContext context, CreateDatabaseTaskParams parameters) {
        log.debug("Create database task {} started with params: {}", context.getTaskExecutionId(), parameters);
        try {
            Thread.sleep(Duration.ofSeconds(10));
            log.debug("Finished creating database task {}", context.getTaskExecutionId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return TaskResult.failed("Task interrupted. ");
        }

        return TaskResult.ok("Database created");
    }
}
