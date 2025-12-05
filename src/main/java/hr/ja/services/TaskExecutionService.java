package hr.ja.services;

import hr.ja.model.TaskExecution;
import hr.ja.model.TaskStatus;
import hr.ja.task.Task;
import hr.ja.task.TaskParameters;
import hr.ja.task.TaskResult;
import hr.ja.repo.TaskExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TaskExecutionService {

    private Map<Long, TaskHolder> runningTask = new ConcurrentHashMap<>();
    private final TaskExecutionRepository taskExecutionRepository;


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean cancel(Long taskExecutionId) {
        TaskHolder holder = runningTask.get(taskExecutionId);
        if (holder == null) {
            return false;
        }
        holder.getContext().markCancelled();
        holder.getFuture().cancel(true);
        TaskExecution te = taskExecutionRepository.findById(taskExecutionId).orElse(null);
        if (te != null) {
            te.setStatus(TaskStatus.CANCELLED);
            te.setResultMessage("Cancelled by user");
            te.setEndTime(Instant.now());
            taskExecutionRepository.save(te);
        }
        runningTask.remove(taskExecutionId);
        return true;
    }


    public TaskExecution getTaskExecution(Long taskExecutionId) {
        return taskExecutionRepository.findById(taskExecutionId).orElse(null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void save(TaskExecution te) {
        taskExecutionRepository.save(te);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected <P extends TaskParameters> TaskExecution createExecutionRecord(Task<P> task, P parameters) {
        TaskExecution taskExecution = new TaskExecution();
        taskExecution.setTaskName(task.getClass().getSimpleName());
        taskExecution.setTaskClass(task.getClass().getName());
        taskExecution.setParametersJson(parameters != null ? parameters.toJson() : null);
        taskExecution.setStatus(TaskStatus.PENDING);
        taskExecution.setResultMessage(null);
        taskExecution.setStartTime(Instant.now());
        taskExecution.setEndTime(null);
        return taskExecutionRepository.save(taskExecution);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void markStarted(Long taskExecutionId) {
        TaskExecution te = getTaskExecution(taskExecutionId);
        if (te == null)
            throw new IllegalArgumentException("TaskExecution has no taskExecution with id " + taskExecutionId);
        te.setStatus(TaskStatus.IN_PROGRESS);
        te.setStartTime(Instant.now());
        taskExecutionRepository.save(te);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void markFinished(Long taskExecutionId, TaskResult result) {
        TaskExecution te = getTaskExecution(taskExecutionId);
        if (te == null) return;
        te.setStatus(result.isSuccess() ? TaskStatus.COMPLETED : TaskStatus.FAILED);
        te.setResultMessage(result.getMessage());
        te.setEndTime(Instant.now());
        taskExecutionRepository.save(te);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void markFailed(Long taskExecutionId, String message) {
        TaskExecution te = getTaskExecution(taskExecutionId);
        if (te == null) return;
        te.setStatus(TaskStatus.FAILED);
        te.setResultMessage(message);
        te.setEndTime(Instant.now());
        taskExecutionRepository.save(te);
    }

    public void addToRunningTasks(TaskHolder holder) {
        runningTask.put(holder.getTaskExecution().getId(), holder);
    }

    public void removeRunningTask(Long executionId) {
        runningTask.remove(executionId);
    }

    public List<TaskHolder> getAllExecutions() {
        return runningTask.values().stream().sorted(new Comparator<TaskHolder>() {
            @Override
            public int compare(TaskHolder o1, TaskHolder o2) {
                return o1.getTaskExecution().getStartTime().compareTo(o2.getTaskExecution().getStartTime());
            }
        }).toList();
    }
}
