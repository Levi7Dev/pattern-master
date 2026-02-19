package patterns.creational.singleton;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private static volatile ConfigManager INSTANCE;
    private Map<String, String> config;

    private ConfigManager(){
        config = new HashMap<>();
    }

    public static ConfigManager getInstance() {
        if (INSTANCE == null) {
            synchronized (ConfigManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ConfigManager();
                }
            }
        }
        return INSTANCE;
    }

    public String get(String key) {
        return config.get(key);
    }

    public void set(String key, String value) {
        config.put(key, value);
    }
}
