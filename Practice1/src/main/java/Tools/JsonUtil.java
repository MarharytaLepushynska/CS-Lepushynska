package Tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String toJson(Object object) {
        try {
            return mapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert to json", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> object) {
        try {
            return mapper.readValue(json, object);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert from json", e);
        }
    }
}
