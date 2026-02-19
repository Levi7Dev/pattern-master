package patterns.behavioral.strategy;

import java.util.Map;

public class CsvFileCreator implements FileCreator{
    @Override
    public String createFile(Map<String, String> data) {
        String result = "";
        for (Map.Entry<String, String> e : data.entrySet()) {
            String key = e.getKey();
            String value = e.getValue();
            result += key + "," + value + "\n";
        }
        return result;
    }
}
