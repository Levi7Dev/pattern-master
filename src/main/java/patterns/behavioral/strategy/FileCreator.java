package patterns.behavioral.strategy;

import java.util.Map;

public interface FileCreator {
    String createFile(Map<String,String> data);
}
