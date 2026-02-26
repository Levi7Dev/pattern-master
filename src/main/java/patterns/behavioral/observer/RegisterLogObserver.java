package patterns.behavioral.observer;

public class RegisterLogObserver implements Observer{
    @Override
    public void onUserRegistered(User user) {
        System.out.println("打印注册日志" + user.getUserId());
    }
}
