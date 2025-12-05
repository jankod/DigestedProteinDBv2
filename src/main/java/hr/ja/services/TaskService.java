package hr.ja.services;

import hr.ja.model.TaskExecution;
import hr.ja.model.TaskStatus;
import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskResult;
import hr.ja.repo.TaskExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    @Qualifier("applicationTaskExecutor")
    private final SimpleAsyncTaskExecutor taskExecutor;

    private final TaskExecutionRepository taskExecutionRepository;

    public void submitJob(Task task) {

        TaskExecution taskExecution = createExecutionRecord(task);

        TaskContext context = new TaskContext();
        taskExecutor.submit(new Runnable() {
            @Override
            public void run() {
                TaskResult taskResult = task.submitTask(context);
            }
        });
    }

    @Transactional()
    public TaskExecution createExecutionRecord(Task task) {
        TaskExecution taskExecution = new TaskExecution();
        taskExecution.setTaskName(task.getClass().getSimpleName());
        taskExecution.setStatus(TaskStatus.PENDING);

        return taskExecutionRepository.save(taskExecution);
    }

    public TaskExecution getTaskExecution(Long taskExecutionId) {
        return taskExecutionRepository.findById(taskExecutionId).orElse(null);
    }
}
