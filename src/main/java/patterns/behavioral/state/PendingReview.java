package patterns.behavioral.state;

public class PendingReview implements ReviewState{
    @Override
    public void approve(ReviewContext context) {
        context.setState(new ApprovedReview());
    }

    @Override
    public void reject(ReviewContext context) {
        context.setState(new RejectedReview());
    }

    @Override
    public void publish(ReviewContext context) {
        throw new IllegalStateException("待审核状态无法发布");
    }

    @Override
    public void resubmit(ReviewContext context) {
        throw new IllegalStateException("待审核状态无需重新提交");
    }
}
