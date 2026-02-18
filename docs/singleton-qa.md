# 单例模式 面试 QA

---

## Q1：除了 DCL，还有哪种方式实现单例是线程安全的？它的原理是什么？

**答：静态内部类（推荐）**

```java
public class Singleton {
    private static class Holder {
        private static final Singleton INSTANCE = new Singleton();
    }
    private Singleton() {}
    public static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

**原理**：依赖 JVM 类加载机制：
- 静态内部类 `Holder` 只有在第一次调用 `getInstance()` 时才被 JVM 加载
- JVM 保证类的静态成员初始化过程线程安全（`<clinit>` 方法由 JVM 加锁执行）
- 天然支持懒加载，无需手写任何同步代码，代码比 DCL 更简洁可靠

---

## Q2：为什么说枚举实现单例是"最安全"的？它解决了 DCL 解决不了的什么问题？

**答：枚举解决了两个 DCL 无法防御的问题**

**① 反射攻击**
- DCL 单例可被反射调用私有构造方法，强行创建第二个实例
- 枚举由 JVM 在底层禁止反射创建实例，尝试时直接抛 `IllegalArgumentException`

**② 反序列化攻击**
- DCL 单例在反序列化时会调用 `readObject()` 创建新对象，破坏单例性
- 枚举的反序列化机制由 JVM 保证始终返回同一个枚举常量

```java
public enum ConfigManager {
    INSTANCE;
    public void doSomething() { }
}
// 使用：ConfigManager.INSTANCE.doSomething()
```

> 《Effective Java》作者 Joshua Bloch 明确推荐：枚举是实现单例的最佳方式。

---

## Q3：Spring 中的 Bean 默认是单例的，它是用 DCL 实现的吗？如果不是，它怎么保证线程安全？

**答：Spring 不使用 DCL，而是用三级缓存（ConcurrentHashMap）管理单例**

Spring 内部维护三级缓存：

| 缓存 | 作用 |
|------|------|
| `singletonObjects`（一级）| 存放完整初始化好的 Bean |
| `earlySingletonObjects`（二级）| 存放早期暴露的 Bean（未完全初始化，用于解决循环依赖）|
| `singletonFactories`（三级）| 存放 Bean 工厂对象 |

**线程安全保障**：
- `ConcurrentHashMap` 保证读操作高并发无锁
- 创建 Bean 时用 `synchronized(this.singletonObjects)` 加锁防止重复创建

**重要区别**：
> Spring 单例是**容器级别**的单例，同一个 `ApplicationContext` 中唯一。
> 不同的 `ApplicationContext` 实例会各自拥有独立的 Bean 实例，不是 JVM 级别的单例。

---

## 知识点速查

| 实现方式 | 线程安全 | 懒加载 | 防反射 | 防反序列化 | 推荐度 |
|---------|---------|--------|--------|-----------|--------|
| 饿汉式 | ✅ | ❌ | ❌ | ❌ | 一般 |
| DCL 双重检查锁 | ✅ | ✅ | ❌ | ❌ | 推荐 |
| 静态内部类 | ✅ | ✅ | ❌ | ❌ | 推荐 |
| 枚举 | ✅ | ❌ | ✅ | ✅ | 最推荐 |
