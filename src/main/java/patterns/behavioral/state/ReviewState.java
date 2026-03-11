package patterns.behavioral.state;

public interface ReviewState {
    void approve(ReviewContext context);
    void reject(ReviewContext context);
    void publish(ReviewContext context);
    void resubmit(ReviewContext context);
}
