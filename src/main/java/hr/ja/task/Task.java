package hr.ja.task;

public interface Task<P extends TaskParameters> {

    TaskResult submitTask(TaskContext context, P parameters);

}
