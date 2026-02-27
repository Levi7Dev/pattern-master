package patterns.creational.builder;

public class SmsTask {

    private final long taskId;
    private final String content;
    private final String phoneNumber;
    private final Long sendTime;
    private final int retryCount;
    private final String remark;

    private SmsTask(Builder builder) {
        this.taskId = builder.taskId;
        this.content = builder.content;
        this.phoneNumber = builder.phoneNumber;
        this.sendTime = builder.sendTime;
        this.retryCount = builder.retryCount;
        this.remark = builder.remark;
    }

    public static class Builder {

        private static final int DEFAULT_RETRY_COUNT = 3;

        private final long taskId;
        private final String content;
        private final String phoneNumber;
        private Long sendTime;
        private int retryCount;
        private String remark;

        public Builder(long taskId, String content, String phoneNumber) {
            this.taskId = taskId;
            this.content = content;
            this.phoneNumber = phoneNumber;
            this.retryCount = DEFAULT_RETRY_COUNT;
        }

        public Builder sendTime(long sendTime) {
            this.sendTime = sendTime;
            return this;
        }

        public Builder retryCount(int retryCount) {
            this.retryCount = retryCount;
            return this;
        }

        public Builder remark(String remark) {
            this.remark = remark;
            return this;
        }

        public SmsTask build() {
            if (this.taskId <= 0 || "".equals(this.content) || "".equals(this.phoneNumber)) {
                throw new IllegalArgumentException("必传参数错误");
            }
            return new SmsTask(this);
        }

    }

    @Override
    public String toString() {
        return "SmsTask{" +
                "taskId=" + taskId +
                ", content='" + content + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", sendTime=" + sendTime +
                ", retryCount=" + retryCount +
                ", remark='" + remark + '\'' +
                '}';
    }
}
