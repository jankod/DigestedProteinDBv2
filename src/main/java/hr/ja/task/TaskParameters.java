package hr.ja.task;

public interface TaskParameters {

    String toJson();

    default void fromJson(String json) {
        throw new UnsupportedOperationException("fromJson method not implemented");
    }
}
