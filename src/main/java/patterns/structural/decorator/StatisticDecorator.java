package patterns.structural.decorator;

public class StatisticDecorator extends AbstractDecorator{

    public StatisticDecorator(IDataQuery wrapped) {
        super(wrapped);
    }

    @Override
    public User query(String userId) {
        long start = System.currentTimeMillis();
        User queried = wrapped.query(userId);
        long cost = System.currentTimeMillis() - start;
        System.out.println("查询耗时(ms)：" + cost);
        return queried;
    }
}
