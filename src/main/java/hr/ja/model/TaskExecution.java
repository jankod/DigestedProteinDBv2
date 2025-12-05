package hr.ja.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("task_execution")
@Getter
@Setter
public class TaskExecution {

    @Id
    private Long id;

    private String taskName;

    private String taskClass;

    private TaskStatus status;

    private String resultMessage;

    private String parametersJson;

    private Instant startTime;

    private Instant endTime;
}

