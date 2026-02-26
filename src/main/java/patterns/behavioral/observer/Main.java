package patterns.behavioral.observer;

public class Main {

    public static void main(String[] args) {
        UserService userService = new UserService();

        NewUserCouponObserver coupon = new NewUserCouponObserver();
        userService.addObserver(coupon);

        RegisterLogObserver printLog = new RegisterLogObserver();
        userService.addObserver(printLog);

        WelcomeEmailObserver welcomeEmail = new WelcomeEmailObserver();
        userService.addObserver(welcomeEmail);

        User user = new User();
        user.setUserId("1111");
        user.setUserName("NiuBi");
        user.setEmail("test@nb.com");

        userService.register(user);
    }

}
