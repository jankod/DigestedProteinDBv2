package hr.ja.services;

import hr.ja.model.TaskExecution;
import hr.ja.model.TaskStatus;
import hr.ja.task.Task;
import hr.ja.task.TaskContext;
import hr.ja.task.TaskParameters;
import hr.ja.task.TaskResult;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
public class TaskService {

    private Map<Long, TaskHolder> runningTask = new ConcurrentHashMap<>();

    @Qualifier("applicationTaskExecutor")
    private final SimpleAsyncTaskExecutor taskExecutor;

    private final TaskExecutionService executionService;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public <P extends TaskParameters> TaskExecution run(Class<? extends Task<P>> taskClass, P parameters) {
        Task<P> task = createTaskFromClass(taskClass);

        TaskExecution execution = executionService.createExecutionRecord(task, parameters);
        TaskContext context = new TaskContext(execution.getId());
        TaskHolder holder = new TaskHolder();
        holder.setTaskExecution(execution);
        holder.setContext(context);
        addToRunningTasks(holder);
        Future<?> future = taskExecutor.submit(() -> runTask(task, parameters, context, execution.getId()));
        holder.setFuture(future);
        return execution;
    }

    public boolean cancel(Long taskExecutionId) {
        TaskHolder holder = runningTask.get(taskExecutionId);
        if (holder == null) {
            return false;
        }
        holder.getContext().markCancelled();
        holder.getFuture().cancel(true);
        TaskExecution te = holder.getTaskExecution();
        if (te != null) {
            te.setStatus(TaskStatus.CANCELLED);
            te.setResultMessage("Cancelled by user");
            te.setEndTime(Instant.now());
            executionService.save(te);
        }
        runningTask.remove(taskExecutionId);
        return true;
    }


    private <P extends TaskParameters> Task<P> createTaskFromClass(Class<? extends Task<P>> taskClass) {
        try {
            return taskClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create task instance", e);
        }
    }

    private <P extends TaskParameters> void runTask(Task<P> task, P parameters, TaskContext context, Long executionId) {
        executionService.markStarted(executionId);
        try {
            TaskResult taskResult = task.execute(context, parameters);
            executionService.markFinished(executionId, taskResult);
        } catch (Exception e) {
            executionService.markFailed(executionId, ExceptionUtils.getStackTrace(e));
        } finally {
            removeRunningTask(executionId);
        }
    }

    public void addToRunningTasks(TaskHolder holder) {
        runningTask.put(holder.getTaskExecution().getId(), holder);
    }

    public void removeRunningTask(Long executionId) {
        runningTask.remove(executionId);
    }

    private final static Comparator<TaskHolder> comparing = Comparator.comparing(o -> o.getTaskExecution().getStartTime());

    public List<TaskHolder> getAllRunningExecutions() {
        return runningTask.values().stream().sorted(comparing).toList();
    }
}
