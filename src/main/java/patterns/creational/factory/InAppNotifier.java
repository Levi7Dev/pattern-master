package patterns.creational.factory;

public class InAppNotifier implements Notifier{
    @Override
    public void send(String message) {
        System.out.println("send app message:" + message);
    }
}
