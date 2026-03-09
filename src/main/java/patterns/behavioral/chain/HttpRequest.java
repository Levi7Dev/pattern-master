package patterns.behavioral.chain;

public class HttpRequest {
    private String ip;
    private int requestCount;

    public HttpRequest(String ip, int requestCount) {
        this.ip = ip;
        this.requestCount = requestCount;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public void setRequestCount(int requestCount) {
        this.requestCount = requestCount;
    }
}
