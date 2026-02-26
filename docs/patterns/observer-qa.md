# 观察者模式（Observer）

## 一、核心概念

定义对象间的**一对多依赖关系**，当被观察者（Subject）状态发生变化时，所有注册的观察者（Observer）都会自动收到通知并执行各自的处理逻辑。

被观察者只依赖观察者**接口**，不依赖任何具体实现，两者完全解耦。

---

## 二、架构设计

```
Subject（被观察者）
├── observers: List<Observer>
├── addObserver(Observer)       ← 注册观察者
├── removeObserver(Observer)    ← 移除观察者
├── notifyObservers(Event)      ← 状态变化时触发
│       │
│       ▼ 逐个调用
Observer（观察者接口）
    void onXxxEvent(Event event)
        │
        ├── ConcreteObserverA   ← 发邮件
        ├── ConcreteObserverB   ← 发优惠券
        └── ConcreteObserverC   ← 记日志
```

---

## 三、编码实现（用户注册场景）

### 观察者接口

```java
public interface Observer {
    void onUserRegistered(User user);  // 携带事件数据，观察者才能处理业务
}
```

### 被观察者：UserService

```java
public class UserService {

    private List<Observer> observers = new ArrayList<>();

    public void register(User user) {
        System.out.println("用户注册：" + user.getUserName());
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
```

### 具体观察者

```java
// 发欢迎邮件
public class WelcomeEmailObserver implements Observer {
    @Override
    public void onUserRegistered(User user) {
        System.out.println("发送欢迎邮件给：" + user.getEmail());
    }
}

// 发新人优惠券
public class NewUserCouponObserver implements Observer {
    @Override
    public void onUserRegistered(User user) {
        System.out.println("给新用户发放优惠券：" + user.getUserName());
    }
}

// 记录注册日志
public class RegisterLogObserver implements Observer {
    @Override
    public void onUserRegistered(User user) {
        System.out.println("记录注册日志，userId：" + user.getUserId());
    }
}
```

### 使用方式

```java
UserService userService = new UserService();
userService.addObserver(new WelcomeEmailObserver());
userService.addObserver(new NewUserCouponObserver());
userService.addObserver(new RegisterLogObserver());

User user = new User();
user.setUserId("1001");
user.setUserName("张三");
user.setEmail("zhangsan@example.com");

userService.register(user);
```

---

## 四、关键设计决策

**观察者接口方法为什么要传 User 参数？**

观察者需要知道"谁注册了"才能做具体处理（发邮件给谁、优惠券发给谁）。没有参数，观察者拿到通知却无从下手，模式就失去意义了。

**User 为什么由外部传入 register()，而不是在方法内部创建？**

现实中用户数据来自前端请求，`UserService` 不可能知道用户填了什么。数据由调用方构造并传入，符合单一职责原则。

---

## 五、现实框架中的体现

| 框架 / 技术 | 对应概念 |
|------------|---------|
| Spring `ApplicationEvent` + `@EventListener` | 观察者模式的框架级实现，自动注入所有监听器 |
| MQ（Kafka / RocketMQ）| 生产者发消息 = 通知，消费者 = 观察者，解耦更彻底（跨进程）|
| Java `Observable` + `Observer` | JDK 内置实现，已在 Java 9 废弃，了解即可 |

**Spring 的增强**：所有实现了监听接口的 Bean 由容器自动注册，`UserService` 完全不需要手动 `addObserver`，这是观察者模式在框架层面的最佳实践。

---

## 六、高频面试题

**Q1：观察者模式和发布订阅模式有什么区别？**

| 对比项 | 观察者模式 | 发布订阅模式 |
|--------|---------|------------|
| 耦合程度 | 被观察者持有观察者列表，有直接引用 | 通过消息中间件完全解耦，互不知道对方 |
| 通信方式 | 同步调用 | 异步消息 |
| 跨进程 | 不支持 | 支持（MQ 跨服务） |
| 典型实现 | Spring ApplicationEvent | Kafka、RocketMQ |

严格来说，观察者模式是发布订阅的一种简化形式，两者思想一致，只是解耦程度不同。

**Q2：观察者模式有什么缺点？**

1. **内存泄漏**：观察者注册后忘记移除，被观察者持有引用导致 GC 无法回收，可用弱引用（`WeakReference`）解决
2. **循环通知**：观察者 A 的更新触发了被观察者状态变化，再次通知 A，形成死循环
3. **顺序不可控**：观察者执行顺序依赖注册顺序，业务有强依赖时需额外处理
4. **同步阻塞**：某个观察者执行慢会阻塞后续观察者，生产中通常改为异步执行

**Q3：如何让观察者异步执行？**

```java
private void notifyAllObservers(User user) {
    for (Observer observer : observers) {
        CompletableFuture.runAsync(() -> observer.onUserRegistered(user));
    }
}
```

或者直接用 Spring `@Async` + `@EventListener`，更优雅。

**Q4：Spring 的 @EventListener 和手写观察者模式有什么关系？**

本质一样，都是观察者模式。区别在于：
- 手写版：`UserService` 持有观察者列表，手动 `addObserver`
- Spring 版：容器扫描所有 `@EventListener` 方法自动注册，`publishEvent()` 触发通知，`UserService` 不需要知道任何观察者的存在，解耦更彻底

---

## 七、适用场景总结

✅ 适合用观察者模式的场景：
- 一个事件需要触发多个后续动作（下单、注册、支付完成后的通知链）
- 模块间需要解耦，不想让核心业务直接依赖通知逻辑
- 观察者列表会动态变化（运行时增删监听器）

❌ 不适合的场景：
- 通知链很长、观察者很多，同步执行会有性能问题 → 改用 MQ 异步处理
- 观察者之间有严格的执行顺序依赖 → 考虑责任链模式
