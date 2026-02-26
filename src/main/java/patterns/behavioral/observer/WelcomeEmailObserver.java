package patterns.behavioral.observer;

public class WelcomeEmailObserver implements Observer{
    @Override
    public void onUserRegistered(User user) {
        System.out.println("欢迎成为新用户" + user.getEmail());
    }
}
