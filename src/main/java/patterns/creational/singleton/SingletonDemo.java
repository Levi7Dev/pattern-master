package patterns.creational.singleton;

import java.util.concurrent.CountDownLatch;

public class SingletonDemo {

    private final static int N = 10;

    public static void main(String[] args) {
        CountDownLatch latch = new CountDownLatch(N);

        for (int i = 0; i < N; i++) {
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        ConfigManager instance = ConfigManager.getInstance();
                        System.out.println(Thread.currentThread().getName() + "---" + instance.hashCode());
                    } finally {
                        latch.countDown();
                    }
                }
            },"thread-" + i);
            t.start();
        }

        try {
            latch.await();
            ConfigManager instance = ConfigManager.getInstance();
            instance.set("name", "good");
            System.out.println(instance.get("name"));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
