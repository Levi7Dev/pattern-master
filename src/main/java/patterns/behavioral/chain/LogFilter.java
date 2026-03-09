package patterns.behavioral.chain;

public class LogFilter extends ApiFilter{

    @Override
    public void apiFilter(HttpRequest req) {
        System.out.println("请求ip:" + req.getIp());
        if (next != null) {
            next.apiFilter(req);
        }
    }
}
