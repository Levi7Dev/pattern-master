package patterns.behavioral.strategy;

import java.util.Map;

public class JsonFileCreator implements FileCreator{
    @Override
    public String createFile(Map<String, String> data) {
        return "json:" + data.toString();
    }
}
