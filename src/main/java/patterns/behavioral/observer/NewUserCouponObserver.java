package patterns.behavioral.observer;

public class NewUserCouponObserver implements Observer{
    @Override
    public void onUserRegistered(User user) {
        System.out.println("给新用户发放优惠券" + user.getUserName());
    }
}
