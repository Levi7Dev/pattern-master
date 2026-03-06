package patterns.structural.proxy;

public interface IPointService {
    void addPoint(String userId, int point);
    void deductPoint(String userId, int point);
}
