package patterns.behavioral.chain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BlackIpsFilter extends ApiFilter {

    private List<String> blackIps = new ArrayList<>();

    public BlackIpsFilter() {
        String [] ips = new String[] {
          "a","b","c"
        };
        blackIps.addAll(Arrays.asList(ips));
    }

    @Override
    public void apiFilter(HttpRequest req) {
        if (blackIps.contains(req.getIp())) {
            System.out.println("ip:" + req.getIp() + " 在黑名单中");
            return;
        }
        if (next != null) {
            next.apiFilter(req);
        }
    }
}
