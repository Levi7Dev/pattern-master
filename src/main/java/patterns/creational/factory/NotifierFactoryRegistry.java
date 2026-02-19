package patterns.creational.factory;

import java.util.HashMap;
import java.util.Map;

/**
 * 工厂注册表：用 Map 管理所有工厂，解决调用方硬编码 new XxxFactory() 的问题
 * 组合了工厂方法模式（扩展性）+ 简单工厂思想（统一入口）
 */
public class NotifierFactoryRegistry {

    private static final Map<String, NotifierFactory> registry = new HashMap<>();

    static {
        registry.put("email", new EmailNotifierFactory());
        registry.put("sms", new SmsNotifierFactory());
        registry.put("inapp", new InAppNotifierFactory());
    }

    public static NotifierFactory getFactory(String type) {
        NotifierFactory factory = registry.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("未知通知类型: " + type);
        }
        return factory;
    }
}
