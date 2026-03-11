package patterns.behavioral.state;

public class ReviewContext {

    private ReviewState state = new PendingReview();

    public void setState(ReviewState state) {
        this.state = state;
    }

    public void approve() {
        this.state.approve(this);
    }

    public void reject() {
        this.state.reject(this);
    }

    public void publish() {
        this.state.publish(this);
    }

    public void resubmit() {
        this.state.resubmit(this);
    }
}
