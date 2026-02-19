package patterns.creational.factory;

public class EmailNotifier implements Notifier{
    @Override
    public void send(String message) {
        System.out.println("send email message:" + message);
    }
}
