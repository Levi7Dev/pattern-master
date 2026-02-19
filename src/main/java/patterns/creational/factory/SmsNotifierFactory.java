package patterns.creational.factory;

public class SmsNotifierFactory extends NotifierFactory {
    @Override
    protected Notifier createNotifier() {
        return new SmsNotifier();
    }
}
