# 策略模式（Strategy Pattern）

## 一、模式概念

定义一族算法，将每个算法封装起来，使它们可以互相替换。策略模式让算法的变化独立于使用算法的客户端。

**核心思想**：把"做什么"和"怎么做"分离。

---

## 二、架构设计

```
Strategy（接口）
    ├── ConcreteStrategyA
    ├── ConcreteStrategyB
    └── ConcreteStrategyC

Context（上下文）
    └── 持有 Strategy，委托执行，可附加前置/后置逻辑

StrategyFactory（工厂）
    └── Map<String, Strategy> 替代 if-else，按类型返回策略
```

**调用链路：**
```
Client
  │
  ▼
StrategyFactory.getStrategy(type)  →  返回具体策略实例
  │
  ▼
Context(strategy)
  │
  ▼
context.executeStrategy(data)  →  多态调用 strategy.execute(data)
```

---

## 三、角色说明

| 角色 | 职责 |
|------|------|
| Strategy 接口 | 定义算法的统一入口方法 |
| ConcreteStrategy | 实现具体算法逻辑 |
| Context | 持有策略引用，屏蔽客户端对具体策略的感知，可附加公共逻辑 |
| StrategyFactory | 用 Map 管理策略实例，消灭 if-else |

---

## 四、本次编码实现

**场景**：报表文件导出系统，支持 CSV / JSON / Excel 三种格式。

**代码位置**：`src/main/java/patterns/behavioral/strategy/`

**关键设计决策**：
- `Map<String, FileCreator>` 在静态块中初始化，避免每次请求都创建策略实例
- `Context` 构造函数注入策略，符合依赖倒置原则
- 新增导出格式只需新增一个实现类 + Factory 中注册一行，原有代码零修改

---

## 五、面试高频题

### Q1：策略模式和 if-else 相比，核心优势是什么？

**A**：if-else 把所有算法逻辑堆在同一个方法里，每新增一种算法就必须修改这个方法，违反了开闭原则（对扩展开放，对修改关闭）。当业务增长时，这个方法会膨胀到几百行，难以维护和测试。

策略模式把每种算法封装成独立的类，新增算法只需新增一个类并在 Factory 的 Map 里注册一行，原有代码不需要任何修改，天然符合开闭原则。同时每个策略类可以独立测试，职责单一。

### Q2：Context 类存在的意义是什么？客户端直接调用 strategy.execute() 不行吗？

**A**：可以运行，但 Context 的价值在于：
1. **屏蔽具体策略**：客户端只依赖 Context，不感知具体策略类，降低耦合
2. **集中附加公共逻辑**：日志记录、权限校验、参数校验、耗时统计等横切逻辑统一写在 Context 里，不需要每个策略类都实现一遍
3. **策略切换的统一入口**：如果需要运行时动态切换策略，Context 提供 setter 方法即可，客户端调用方式不变

### Q3：策略模式在 Spring 框架中有哪些实际应用？

**A**：
- **Resource 加载策略**：`ResourceLoader` 根据路径前缀（`classpath:`、`file:`、`http:`）选择不同的 `Resource` 实现
- **事务管理**：`PlatformTransactionManager` 是策略接口，`DataSourceTransactionManager`、`JpaTransactionManager` 是具体策略
- **HandlerMapping**：Spring MVC 中不同的 `HandlerMapping` 实现（`RequestMappingHandlerMapping`、`BeanNameUrlHandlerMapping`）是策略
- **实际业务中的 Spring 写法**：所有策略实现类加 `@Component`，通过 `@Autowired List<Strategy>` 或 `Map<String, Strategy>` 注入，用 Spring 容器管理策略，替代手写 Factory

---

## 六、常见陷阱

| 陷阱 | 说明 |
|------|------|
| 策略类行为相同 | 不同策略输出结果一样，模式失去意义，必须保证每个策略有差异行为 |
| 循环内字符串 `+=` | `String` 不可变，每次 `+=` 创建新对象，循环内应用 `StringBuilder` |
| 策略类有状态 | Factory 的 Map 中存的是单例策略，策略类不能有成员变量存储请求状态，否则线程不安全 |
| 策略过多时 Factory 臃肿 | 可结合 Spring `@Component` + 自动注入，让容器管理策略注册，无需手动维护 Map |

---

## 七、适用场景判断

满足以下条件时考虑策略模式：
- 同一行为有多种实现方式，且未来可能继续扩展
- 存在大量 if-else / switch 判断类型然后执行不同逻辑
- 需要对算法进行独立测试

**不适合的场景**：策略只有 2~3 种且几乎不会扩展，用 if-else 反而更直观。
