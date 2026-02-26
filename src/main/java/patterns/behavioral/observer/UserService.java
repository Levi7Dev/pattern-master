package patterns.behavioral.observer;

import java.util.ArrayList;
import java.util.List;


public class UserService {

    private final List<Observer> observers = new ArrayList<>();

    public void register(User user) {
        System.out.println("用户注册");

        notifyAllObservers(user);
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public boolean removeObserver(Observer observer) {
        return observers.remove(observer);
    }

    private void notifyAllObservers(User user) {
        for (Observer observer : observers) {
            observer.onUserRegistered(user);
        }
    }
}
