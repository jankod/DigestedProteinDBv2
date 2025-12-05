package hr.ja.services;

import hr.ja.model.TaskExecution;
import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskParameters;
import hr.ja.task.TaskResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
public class TaskSubmitService {


    @Qualifier("applicationTaskExecutor")
    private final SimpleAsyncTaskExecutor taskExecutor;

    private final TaskExecutionService taskService;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public <P extends TaskParameters> TaskExecution submit(Class<? extends Task<P>> taskClass, P parameters) {
        Task<P> task = createTaskFromClass(taskClass);

        TaskExecution execution = taskService.createExecutionRecord(task, parameters);
        TaskContext context = new TaskContext(execution.getId());
        TaskHolder holder = new TaskHolder();
        holder.setTaskExecution(execution);
        holder.setContext(context);
        taskService.addToRunningTasks(holder);
        Future<?> future = taskExecutor.submit(() -> runTask(task, parameters, context, execution.getId()));
        holder.setFuture(future);
        return execution;
    }

    private <P extends TaskParameters> Task<P> createTaskFromClass(Class<? extends Task<P>> taskClass) {
        try {
            return taskClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create task instance", e);
        }
    }

    private <P extends TaskParameters> void runTask(Task<P> task, P parameters, TaskContext context, Long executionId) {
        taskService.markStarted(executionId);
        try {
            TaskResult taskResult = task.submitTask(context, parameters);
            taskService.markFinished(executionId, taskResult);
        } catch (Exception e) {
            taskService.markFailed(executionId, e.getMessage());
        } finally {
            taskService.removeRunningTask(executionId);
        }
    }
}
