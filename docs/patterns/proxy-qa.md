# 代理模式 — 面试 QA

---

## Q1：代理模式解决了什么问题？

**问题背景：**

业务类直接承担日志、权限、监控等横切逻辑，导致职责混乱：

```java
public Order getOrder(Long orderId) {
    checkAuth();          // 不属于业务
    log.info("查询订单"); // 不属于业务
    long start = System.currentTimeMillis();

    Order order = orderDao.findById(orderId); // 真正的业务

    log.info("耗时: {}ms", System.currentTimeMillis() - start); // 不属于业务
    return order;
}
```

**代理模式的做法：**

业务类只写业务，代理类专门承担横切逻辑，调用方通过代理间接访问目标：

```
调用方 → Proxy（日志/权限/监控）→ RealSubject（纯业务）
```

---

## Q2：静态代理、JDK 动态代理、CGLIB 代理有什么区别？

| 方式 | 实现机制 | 要求 | 缺点 |
|------|---------|------|------|
| 静态代理 | 手写代理类，实现同一接口 | 无 | 每个目标类要写一个代理类，类数量膨胀 |
| JDK 动态代理 | 运行时生成代理类，基于接口 | 目标类必须实现接口 | 无法代理没有接口的类 |
| CGLIB 代理 | 运行时生成子类，基于继承 | 无需接口 | 不能代理 `final` 类和 `final` 方法 |

**Spring AOP 的选择策略：**
- 目标类实现了接口 → JDK 动态代理
- 目标类没有接口 → CGLIB 代理

---

## Q3：代理模式和装饰器模式有什么区别？

两者结构几乎相同（都持有目标对象引用 + 实现同一接口），区别在**意图**：

| 对比项 | 代理模式 | 装饰器模式 |
|--------|---------|-----------|
| 目的 | 控制访问（权限、日志、懒加载） | 增强功能（叠加新能力）|
| 目标对象来源 | 代理内部决定，调用方不感知 | 由调用方传入，调用方主动组合 |
| 调用方是否知道目标 | 不知道（透明） | 知道（主动组合）|
| 典型场景 | Spring AOP、RPC 远程代理 | Java IO 流、缓存/限流叠加 |

**一句话：** 代理是"保安把门"，装饰器是"锦上添花"。

---

## Q4：多个代理如何组合？组合顺序有影响吗？

多个代理可以任意嵌套组合，每个代理只负责一个职责：

```java
// 校验在外，日志在内：校验失败不会有日志
IPointService service = new ValidationProxy(new LogProxy(new PointServiceImpl()));

// 日志在外，校验在内：每次请求都有日志，包括校验失败的
IPointService service = new LogProxy(new ValidationProxy(new PointServiceImpl()));
```

**顺序影响行为，取决于业务需求：**

| 需求 | 推荐顺序 |
|------|---------|
| 只记录成功操作的日志 | ValidationProxy → LogProxy → Impl |
| 记录所有请求（包括非法请求），便于排查 | LogProxy → ValidationProxy → Impl |

---

## Q5：Spring AOP 用的是哪种代理？底层原理是什么？

Spring AOP 是**动态代理**，底层有两种实现：

**JDK 动态代理（目标类有接口时）：**
```java
// 运行时生成代理类，实现目标接口
Proxy.newProxyInstance(
    classLoader,
    new Class[]{IOrderService.class},
    (proxy, method, args) -> {
        // 前置逻辑
        Object result = method.invoke(target, args);
        // 后置逻辑
        return result;
    }
);
```

**CGLIB（目标类无接口时）：**
- 运行时生成目标类的子类
- 子类重写父类方法，在方法前后插入增强逻辑
- 本质是字节码增强

**Spring 事务 `@Transactional` 的原理就是代理：**
1. Spring 为 Service 生成代理对象
2. 调用方拿到的是代理，不是真实对象
3. 代理在方法前开启事务，方法后提交/回滚

---

## Q6：代理模式有什么常见的陷阱？

**陷阱：同类内部调用绕过代理**

```java
@Service
public class OrderServiceImpl implements IOrderService {
    public void createOrder() {
        this.getOrder(1L); // ← 直接调用自身，不经过代理
    }

    @Transactional
    public Order getOrder(Long orderId) { ... }
}
```

`this.getOrder()` 是直接调用真实对象的方法，绕过了 Spring 代理，`@Transactional` 不会生效。

**解决方案：**
- 通过 `ApplicationContext.getBean()` 获取代理对象再调用
- 使用 `AopContext.currentProxy()` 获取当前代理
- 将方法拆分到不同的 Service 类中

---

## 架构设计

```
┌─────────────┐
│   调用方     │
└──────┬──────┘
       │ 只依赖接口
       ▼
┌──────────────────────────────┐
│  IPointService（公共接口）    │
└──────┬───────────────────────┘
       │
┌──────┴───────────────────────────────────────────┐
│         ValidationProxy（校验代理）               │
│  point <= 0 → 抛出 IllegalArgumentException      │
│  point > 0  → 调用 target                        │
└──────┬───────────────────────────────────────────┘
       │
┌──────┴───────────────────────────────────────────┐
│         LogProxy（日志代理）                      │
│  前置：打印方法名、userId、point                   │
│  调用 target                                     │
│  后置：打印执行完成                               │
└──────┬───────────────────────────────────────────┘
       │
┌──────┴───────────────────────────────────────────┐
│         PointServiceImpl（真实对象）              │
│  只关心业务：积分增减逻辑                          │
└──────────────────────────────────────────────────┘
```

---

## 知识点速查

| 要点 | 说明 |
|------|------|
| 核心思想 | 控制对目标对象的访问，不修改目标类 |
| 静态代理缺点 | 每个目标类要写一个代理类，类数量膨胀 |
| JDK 动态代理要求 | 目标类必须实现接口 |
| CGLIB 限制 | 不能代理 final 类/方法 |
| Spring AOP 选择 | 有接口用 JDK，无接口用 CGLIB |
| 常见陷阱 | 同类内部 this 调用绕过代理，@Transactional 失效 |
| vs 装饰器 | 代理控制访问（透明），装饰器增强功能（调用方主动组合）|
| 现实案例 | Spring AOP、MyBatis Mapper 接口、RPC 框架、@Transactional |
