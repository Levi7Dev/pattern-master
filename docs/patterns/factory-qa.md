# 工厂方法模式 — 面试 QA

---

## Q1：工厂方法模式和简单工厂模式有什么区别？各自适合什么场景？

**结构上：**
- 简单工厂：一个工厂类，内部用 `if-else` 判断返回不同产品
- 工厂方法：一个工厂体系（抽象工厂 + 多个具体工厂子类），每个子类只负责创建一种产品

**开闭原则上：**
- 简单工厂新增产品 → 必须修改工厂类的 `if-else` → 违反开闭原则
- 工厂方法新增产品 → 新增一个工厂子类，原有代码一行不动 → 符合开闭原则

**适用场景：**
- 简单工厂：产品种类少且稳定，不会频繁扩展，追求简单
- 工厂方法：产品种类可能扩展，需要对修改关闭、对扩展开放

**一句话记住核心区别：**
> 简单工厂把"判断"写在工厂里，工厂方法把"判断"转移给了调用方（选择用哪个工厂子类）。

---

## Q2：Spring 中哪里用到了工厂方法模式？

`BeanFactory` 是抽象工厂，`getBean()` 是工厂方法，`ApplicationContext` 的各种实现类（如 `ClassPathXmlApplicationContext`、`AnnotationConfigApplicationContext`）是具体工厂子类，各自决定怎么加载和创建 Bean。

调用方只依赖 `BeanFactory.getBean()`，不关心 Bean 是怎么创建的。

| 工厂方法模式 | Spring 中对应 |
|------------|-------------|
| 抽象工厂 | `BeanFactory` |
| 工厂方法 | `getBean()` |
| 具体工厂 | `ClassPathXmlApplicationContext` 等 |
| 产品 | 各种 Bean |

---

## Q3：工厂方法模式有什么缺点？

每新增一个产品，就要同时新增一个产品类 + 一个工厂类，类的数量成对增长。产品种类多的时候，类文件数量膨胀，维护成本上升。

---

## Q4：实际项目中调用方怎么知道该用哪个工厂？

实际项目中调用方不会硬编码 `new XxxFactory()`，而是用**工厂方法 + 注册表**的组合：

```java
public class NotifierFactoryRegistry {
    private static final Map<String, NotifierFactory> registry = new HashMap<>();

    static {
        registry.put("email", new EmailNotifierFactory());
        registry.put("sms", new SmsNotifierFactory());
        registry.put("inapp", new InAppNotifierFactory());
    }

    public static NotifierFactory getFactory(String type) {
        NotifierFactory factory = registry.get(type);
        if (factory == null) throw new IllegalArgumentException("未知类型: " + type);
        return factory;
    }
}

// 调用方：类型来自订单/配置/数据库，运行时决定
NotifierFactoryRegistry.getFactory(order.getNotifyType()).sendMessage("下单成功");
```

新增渠道时：新增产品类 + 工厂类 + 注册一行，调用方代码一行不动。

---

## 知识点速查

| 对比项 | 简单工厂 | 工厂方法 |
|--------|---------|---------|
| 结构 | 一个工厂类 | 抽象工厂 + 多个子类 |
| 扩展方式 | 改原有代码 | 新增子类 |
| 开闭原则 | ❌ 违反 | ✅ 符合 |
| 类数量 | 少 | 多（成对增长）|
| 适用场景 | 产品少且稳定 | 产品可能频繁扩展 |
