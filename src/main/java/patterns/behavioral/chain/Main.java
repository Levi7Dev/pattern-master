package patterns.behavioral.chain;

public class Main {
    public static void main(String[] args) {
        HttpRequest request = new HttpRequest("a", 100);

        ApiFilter blackFilter = new BlackIpsFilter();
        ApiFilter limitFilter = new IpLimitFilter();
        ApiFilter logFilter = new LogFilter();

        logFilter.setNext(blackFilter).setNext(limitFilter);

        logFilter.apiFilter(request);
    }
}
