package patterns.creational.factory;

public class SmsNotifier implements Notifier{
    @Override
    public void send(String message) {
        System.out.println("send sms message:" + message);
    }
}
