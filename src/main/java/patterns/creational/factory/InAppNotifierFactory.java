package patterns.creational.factory;

public class InAppNotifierFactory extends NotifierFactory{
    @Override
    protected Notifier createNotifier() {
        return new InAppNotifier();
    }
}
