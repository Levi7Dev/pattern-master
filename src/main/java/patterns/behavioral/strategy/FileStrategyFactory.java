package patterns.behavioral.strategy;

import java.util.HashMap;
import java.util.Map;

public class FileStrategyFactory {
    private static final Map<String, FileCreator> strategy = new HashMap<>();

    static {
        strategy.put("json", new JsonFileCreator());
        strategy.put("csv", new CsvFileCreator());
        strategy.put("excel", new ExcelFileCreator());
    }

    public static FileCreator getStrategy(String type) {
        FileCreator fileCreator = strategy.get(type);
        if (fileCreator == null) {
            throw new IllegalArgumentException("type不存在");
        }
        return fileCreator;
    }
}
