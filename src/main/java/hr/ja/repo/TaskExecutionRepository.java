package hr.ja.repo;

import hr.ja.model.TaskExecution;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface TaskExecutionRepository extends CrudRepository<TaskExecution, Long> {
    List<TaskExecution> findAllByOrderByStartTimeDesc();

}
