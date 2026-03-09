package patterns.behavioral.chain;

public abstract class ApiFilter {
    protected ApiFilter next;

    public ApiFilter setNext(ApiFilter next) {
        this.next = next;
        return this.next;
    }

    public abstract void apiFilter(HttpRequest req);
}
