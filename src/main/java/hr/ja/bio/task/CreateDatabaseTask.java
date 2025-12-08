package hr.ja.bio.task;

import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskResult;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;


@Slf4j
public class CreateDatabaseTask implements Task<CreateDatabaseTaskParams> {

    @Override
    public TaskResult execute(TaskContext context, CreateDatabaseTaskParams parameters) {
        log.debug("Create database task {} started with params: {}", context.getTaskExecutionId(), parameters);
        try {
            final int max = 100;

            for (int i = 0; i <= max; i++) {
                context.checkCancelled();

                Thread.sleep(Duration.ofSeconds(1));
//                if (context.isCancelled()) {
//                    log.debug("Create database task {} was cancelled", context.getTaskExecutionId());
//                    return TaskResult.failed("Task was cancelled");
//                }

                context.updateProgress("Creating database... " + (i) + "% completed", i);
            }
            log.debug("Finished creating database task {}", context.getTaskExecutionId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return TaskResult.failed("Task interrupted. ");
        }

        return TaskResult.ok("Database created");
    }
}
