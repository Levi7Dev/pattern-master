package patterns.structural.proxy;

public class PointServiceValidationProxy implements IPointService{
    private final IPointService target;

    public PointServiceValidationProxy(IPointService target) {
        this.target = target;
    }

    @Override
    public void addPoint(String userId, int point) {
        if (point <= 0) {
            throw new IllegalArgumentException("point wrong");
        }
        target.addPoint(userId, point);
    }

    @Override
    public void deductPoint(String userId, int point) {
        if (point <= 0) {
            throw new IllegalArgumentException("point wrong");
        }
        target.deductPoint(userId, point);
    }
}
