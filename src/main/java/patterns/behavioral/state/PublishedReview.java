package patterns.behavioral.state;

public class PublishedReview implements ReviewState{
    @Override
    public void approve(ReviewContext context) {
        throw new IllegalStateException("已发布，无法再次审核");
    }

    @Override
    public void reject(ReviewContext context) {
        throw new IllegalStateException("已发布，无法拒绝");
    }

    @Override
    public void publish(ReviewContext context) {
        throw new IllegalStateException("已发布，无需重复发布");
    }

    @Override
    public void resubmit(ReviewContext context) {
        throw new IllegalStateException("已发布，无需重新提交");
    }
}
