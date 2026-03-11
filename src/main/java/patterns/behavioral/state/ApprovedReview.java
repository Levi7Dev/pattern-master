package patterns.behavioral.state;

public class ApprovedReview implements ReviewState{
    @Override
    public void approve(ReviewContext context) {
        throw new IllegalStateException("审核已通过，无需重复审核");
    }

    @Override
    public void reject(ReviewContext context) {
        throw new IllegalStateException("审核已通过，无法拒绝");
    }

    @Override
    public void publish(ReviewContext context) {
        context.setState(new PublishedReview());
        System.out.println("视频发布成功");
    }

    @Override
    public void resubmit(ReviewContext context) {
        throw new IllegalStateException("审核已通过，无需重新提交");
    }
}
