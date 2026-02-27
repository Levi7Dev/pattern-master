# 装饰器模式 — 面试 QA

---

## Q1：装饰器模式解决了什么问题？为什么不直接用继承？

**问题背景：**

当需要给一个类动态叠加多种功能时，继承会导致"类爆炸"：

```
SmsSender
├── LoggingSmsSender
├── AuthSmsSender
├── LoggingAuthSmsSender      ← 2种功能组合
├── RateLimitSmsSender
├── LoggingRateLimitSmsSender ← 又一种组合
└── ...                       ← n种功能 = 2ⁿ个子类
```

**装饰器模式的做法：**

用"包装"代替继承，每个装饰器只负责一个增强，运行时自由组合：

```java
// 运行时任意叠加，顺序随意
IDataQuery query = new CacheDecorator(
                       new StatisticDecorator(
                           new DataQueryService()));
```

**继承 vs 装饰器对比：**

| 对比项 | 继承 | 装饰器 |
|--------|------|--------|
| 组合方式 | 编译期固定 | 运行时动态 |
| 类数量 | 指数级增长（2ⁿ） | 线性增长（n个装饰器）|
| 扩展方式 | 修改或新增子类 | 新增一个装饰器类 |
| 对原类影响 | 依赖父类实现 | 完全不修改原类 |
| 开闭原则 | ❌ 容易违反 | ✅ 符合 |

---

## Q2：装饰器模式和代理模式有什么区别？

两者结构非常相似（都持有被包装对象的引用），但**意图不同**：

| 对比项 | 装饰器模式 | 代理模式 |
|--------|-----------|---------|
| 目的 | 增强对象功能（加法） | 控制对象访问（门卫）|
| 包装对象来源 | 由调用方传入（透明） | 代理自己决定（不透明）|
| 典型场景 | 缓存、日志、限流叠加 | 权限控制、懒加载、远程调用 |
| 调用方感知 | 知道自己在组合装饰器 | 不知道访问的是代理 |

**一句话记住：**
> 装饰器是"锦上添花"，代理是"保安把门"。

---

## Q3：Java IO 流是怎么用装饰器模式的？

Java IO 是装饰器模式最经典的现实案例：

```java
// 层层包装，每层加一个能力
InputStream is = new BufferedInputStream(   // 加缓冲
                     new FileInputStream("file.txt")); // 真实读文件

// 更复杂的组合
BufferedReader br = new BufferedReader(     // 加行读取
                       new InputStreamReader( // 字节转字符
                           new FileInputStream("file.txt")));
```

对应关系：

| 装饰器角色 | Java IO 中的对应 |
|-----------|----------------|
| Component 接口 | `InputStream` / `OutputStream` |
| ConcreteComponent | `FileInputStream`、`ByteArrayInputStream` |
| 抽象装饰器 | `FilterInputStream` |
| 具体装饰器 | `BufferedInputStream`、`DataInputStream` |

---

## Q4：抽象装饰器（AbstractDecorator）是必须的吗？

不是必须的，但强烈建议保留。

**不加抽象装饰器**：每个具体装饰器都要自己持有 `wrapped` 引用并写构造函数，代码重复。

**加了抽象装饰器**：
- `wrapped` 字段和构造函数只写一次
- `final` 修饰 `wrapped`，防止子类误修改
- 语义更清晰，一眼看出这是装饰器体系

```java
public abstract class AbstractDecorator implements IDataQuery {
    protected final IDataQuery wrapped;   // final：不可变，明确语义

    public AbstractDecorator(IDataQuery wrapped) {
        this.wrapped = wrapped;
    }
    // 不强制实现 query()，让子类各自决定增强逻辑
}
```

---

## Q5：缓存装饰器中，缓存回写为什么不能漏掉？

缓存装饰器的正确逻辑是"旁路缓存（Cache-Aside）"模式：

```
读请求 → 查缓存
           ├── 命中 → 直接返回
           └── 未命中 → 查库 → 【回写缓存】 → 返回
```

**漏掉回写的后果**：缓存永远是空的，每次请求都穿透到数据库，缓存装饰器形同虚设，还白白增加了一次 `cache.get()` 的开销。

```java
// 正确写法
public User query(String userId) {
    User user = cache.get(userId);
    if (user != null) {
        return user;          // 命中，直接返回
    }
    User queried = wrapped.query(userId);
    cache.put(userId, queried); // ← 回写，不能漏
    return queried;
}
```

---

## Q6：装饰器的组合顺序会影响结果吗？

**会影响**，顺序决定了调用链的执行顺序。

以本项目为例：

```java
// 顺序 A：Cache 在外，Statistic 在内
new CacheDecorator(new StatisticDecorator(new DataQueryService()))
```

执行链：`Cache → Statistic → DataQueryService`

- 缓存命中时：Statistic **不执行**（被 Cache 短路），耗时统计不记录缓存命中的请求
- 缓存未命中时：Statistic 统计的是真实查库耗时

```java
// 顺序 B：Statistic 在外，Cache 在内
new StatisticDecorator(new CacheDecorator(new DataQueryService()))
```

- **每次请求都会统计耗时**，包括缓存命中的情况
- 缓存命中时耗时接近 0ms，可以用来监控缓存命中率

**选哪种顺序取决于业务需求**：想监控全量请求耗时 → Statistic 在外；只想统计真实查库耗时 → Statistic 在内。

---

## 架构设计

```
┌──────────────────────────────────────────────────┐
│              IDataQuery（组件接口）                │
│              + query(userId): User                │
└──────┬───────────────────────┬───────────────────┘
       │                       │
┌──────┴──────────┐   ┌────────┴──────────────────┐
│ DataQueryService│   │   AbstractDecorator        │
│（真实被装饰对象） │   │ - final IDataQuery wrapped │
│                 │   │ + AbstractDecorator(wrapped)│
└─────────────────┘   └────────┬──────────────────┘
                               │
              ┌────────────────┴─────────────────┐
              │                                   │
   ┌──────────┴──────────┐          ┌─────────────┴──────────┐
   │   CacheDecorator    │          │   StatisticDecorator   │
   │ - Map<String, User> │          │                        │
   │ + query():          │          │ + query():             │
   │   先查缓存           │          │   记录 start 时间戳     │
   │   miss → 查下层      │          │   调用 wrapped.query() │
   │   回写缓存           │          │   打印耗时              │
   └─────────────────────┘          └────────────────────────┘

调用方组合示例：
CacheDecorator
  └─ StatisticDecorator
       └─ DataQueryService   （真实查库）
```

---

## 知识点速查

| 要点 | 说明 |
|------|------|
| 核心思想 | 用组合代替继承，运行时动态叠加功能 |
| 必要角色 | Component 接口、ConcreteComponent、AbstractDecorator、具体装饰器 |
| wrapped 字段 | 用 `final` 修饰，防止子类误修改 |
| 缓存装饰器关键 | 缓存 miss 后必须回写，否则缓存永远为空 |
| 组合顺序 | 影响调用链，根据业务决定哪个装饰器在外层 |
| vs 继承 | 装饰器是运行时组合，继承是编译期固定，n 种功能继承需 2ⁿ 个子类 |
| vs 代理 | 装饰器增强功能，代理控制访问；装饰器由调用方组合，代理对调用方透明 |
| 现实案例 | Java IO 流、Spring AOP、Servlet Filter、MyBatis Plugin |
