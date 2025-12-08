package hr.ja.task;

public interface TaskListener {

    void onUpdateProgress(Long taskExecutionId, String message, int percent);

    void onAddLog(Long taskExecutionId, String message);

}
