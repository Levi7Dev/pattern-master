package patterns.behavioral.state;

public class RejectedReview implements ReviewState{
    @Override
    public void approve(ReviewContext context) {
        throw new IllegalStateException("已拒绝，无法直接审核通过，请重新提交后再审核");
    }

    @Override
    public void reject(ReviewContext context) {
        throw new IllegalStateException("已拒绝，无需再次拒绝");
    }

    @Override
    public void publish(ReviewContext context) {
        throw new IllegalStateException("已拒绝，无法发布");
    }

    @Override
    public void resubmit(ReviewContext context) {
        context.setState(new PendingReview());
        System.out.println("重新提交成功，等待审核");
    }
}
