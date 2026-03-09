package patterns.behavioral.chain;

public class IpLimitFilter extends ApiFilter{

    public static final int LIMIT = 10;

    @Override
    public void apiFilter(HttpRequest req) {
        if (req.getRequestCount() > LIMIT) {
            System.out.println("ip:" + req.getIp() + "请求次数超过限流值，" + "count:" + req.getRequestCount());
            return;
        }
        System.out.println("请求完成");
    }
}
