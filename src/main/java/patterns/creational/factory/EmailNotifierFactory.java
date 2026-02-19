package patterns.creational.factory;

public class EmailNotifierFactory extends NotifierFactory{
    @Override
    protected Notifier createNotifier() {
        return new EmailNotifier();
    }
}
