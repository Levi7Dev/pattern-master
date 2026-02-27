package patterns.structural.decorator;

import java.util.HashMap;
import java.util.Map;

public class CacheDecorator extends AbstractDecorator{

    private final Map<String, User> cache = new HashMap<>();

    public CacheDecorator(IDataQuery wrapped) {
        super(wrapped);
    }

    @Override
    public User query(String userId) {
        System.out.println("缓存查询用户，userId:" + userId);
        User user = cache.get(userId);
        if (user != null) {
            System.out.println("命中缓存..");
            return user;
        }
        User queried = wrapped.query(userId);
        cache.put(userId, queried);
        return queried;
    }
}
