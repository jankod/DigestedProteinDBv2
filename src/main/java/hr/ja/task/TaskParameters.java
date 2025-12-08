package hr.ja.task;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;

public interface TaskParameters {


    default String toJson(ObjectMapper mapper) {
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    default void copyFromJson(String json, ObjectMapper mapper) {
        try {
            //return (T) mapper.readValue(json, this.getClass());
            mapper.readerForUpdating(this).readValue(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize TaskParameters", e);
        }
    }

    default String description() {
        return "-";
    }
}
