package patterns.behavioral.state;

public class Main {
    public static void main(String[] args) {
        // 正常流程：待审核 → 审核通过 → 已上线
        System.out.println("=== 正常审核流程 ===");
        ReviewContext context = new ReviewContext();
        context.approve();   // 待审核 → 审核通过
        context.publish();   // 审核通过 → 已上线
        context.publish();   // 非法：已发布，无需重复发布

        // 拒绝后重新提交流程：待审核 → 审核拒绝 → 待审核 → 审核通过 → 已上线
        System.out.println("\n=== 拒绝后重新提交流程 ===");
        ReviewContext context2 = new ReviewContext();
        context2.reject();   // 待审核 → 审核拒绝
        try {
            context2.approve();  // 非法：已拒绝，无法直接通过
        } catch (IllegalStateException e) {
            System.out.println("异常拦截: " + e.getMessage());
        }
        context2.resubmit(); // 审核拒绝 → 待审核
        context2.approve();  // 待审核 → 审核通过
        context2.publish();  // 审核通过 → 已上线
    }
}
