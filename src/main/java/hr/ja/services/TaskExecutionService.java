package hr.ja.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import hr.ja.model.TaskExecution;
import hr.ja.model.TaskStatus;
import hr.ja.repo.TaskExecutionRepository;
import hr.ja.task.Task;
import hr.ja.task.TaskListener;
import hr.ja.task.TaskParameters;
import hr.ja.task.TaskResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskExecutionService {

    private final TaskExecutionRepository taskExecutionRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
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

        // TODO: task name from annotation if present or other source
        taskExecution.setTaskName(task.getClass().getSimpleName());
        taskExecution.setTaskClass(task.getClass().getName());
        taskExecution.setParametersJson(parameters != null ? parameters.toJson(objectMapper) : null);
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


    public List<TaskExecution> getAllExecutions() {
        return taskExecutionRepository.findAllByOrderByStartTimeDesc();
    }


}
