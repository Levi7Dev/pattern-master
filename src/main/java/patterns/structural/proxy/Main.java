package patterns.structural.proxy;

public class Main {
    public static void main(String[] args) {
        IPointService pointService = new PointServiceValidationProxy(new PointServiceLogProxy(new PointServiceImpl()));
        pointService.addPoint("111", -1);
        pointService.deductPoint("111", -2);
    }
}
