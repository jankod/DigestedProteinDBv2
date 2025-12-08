package hr.ja.task;

public interface Task<P extends TaskParameters> {

    TaskResult execute(TaskContext context, P parameters);

}
