package hr.ja.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("app_user")
@Getter
@Setter
public class TaskExecution {

    @Id
    private Long id;

    String taskName;

    TaskStatus status;

    String resultMessage;

    // start stoped timestamps
    Instant startTime;

    Instant endTime;
}


