package patterns.behavioral.strategy;

import java.util.Map;

public class ExcelFileCreator implements FileCreator{
    @Override
    public String createFile(Map<String, String> data) {
        return "excel:" + data.toString();
    }
}
