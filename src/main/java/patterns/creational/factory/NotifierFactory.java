package patterns.creational.factory;

public abstract class NotifierFactory {

    // 子类创建具体的Notifier，父类只定义
    protected abstract Notifier createNotifier();

    public void sendMessage(String message) {
        Notifier notifier = createNotifier();
        notifier.send(message);
    }
}
