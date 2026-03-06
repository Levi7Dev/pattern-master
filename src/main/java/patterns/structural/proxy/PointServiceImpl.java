package patterns.structural.proxy;

import java.util.HashMap;
import java.util.Map;

public class PointServiceImpl implements IPointService{
    private final Map<String, Integer> pointMapping;

    public PointServiceImpl() {
        pointMapping = new HashMap<>();
    }

    @Override
    public void addPoint(String userId, int point) {
        pointMapping.put(userId, pointMapping.getOrDefault(userId,0) + point);
    }

    @Override
    public void deductPoint(String userId, int point) {
        pointMapping.put(userId, pointMapping.getOrDefault(userId, 0) - point);
    }
}
