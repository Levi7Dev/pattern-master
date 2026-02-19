package patterns.behavioral.strategy;

import java.util.Map;

public class FileStrategyContext {

    private FileCreator fileCreator;

    public FileStrategyContext(FileCreator creator) {
        this.fileCreator = creator;
    }

    public String executeStrategy(Map<String,String> data) {
        return fileCreator.createFile(data);
    }
}
