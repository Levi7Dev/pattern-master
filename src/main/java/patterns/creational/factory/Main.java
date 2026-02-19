package patterns.creational.factory;

public class Main {

    public static void main(String[] args) {
        // 方式一：直接使用具体工厂（调用方需要知道工厂类型）
        NotifierFactory factory;
        factory = new EmailNotifierFactory();
        factory.sendMessage("email");

        factory = new SmsNotifierFactory();
        factory.sendMessage("sms");

        factory = new InAppNotifierFactory();
        factory.sendMessage("app");

        System.out.println("---");

        // 方式二：通过注册表获取工厂（类型来自外部，调用方无需感知具体工厂）
        String[] types = {"email", "sms", "inapp"};
        for (String type : types) {
            NotifierFactoryRegistry.getFactory(type).sendMessage(type + " 通知内容");
        }
    }
}
