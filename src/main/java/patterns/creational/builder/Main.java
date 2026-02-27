package patterns.creational.builder;

public class Main {

    public static void main(String[] args) {
        long taskId = 11;
        String content = "content";
        String phoneNumber = "123";

        SmsTask smsTask = new SmsTask.Builder(taskId, content, phoneNumber)
                .sendTime(11111)
                .retryCount(5)
                .build();

        System.out.println(smsTask.toString());
    }

}
