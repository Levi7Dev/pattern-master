package patterns.structural.proxy;

public class PointServiceLogProxy implements IPointService{
    private final IPointService target;

    public PointServiceLogProxy(IPointService target) {
        this.target = target;
    }

    @Override
    public void addPoint(String userId, int point) {
        System.out.println("addPoint, user:" + userId + " addNumber:" + point);
        target.addPoint(userId, point);
        System.out.println("addPoint 执行完成, user:" + userId);
    }

    @Override
    public void deductPoint(String userId, int point) {
        System.out.println("deductPoint, user:" + userId + " deductNumber:" + point);
        target.deductPoint(userId, point);
        System.out.println("deductPoint 执行完成, user:" + userId);
    }
}
