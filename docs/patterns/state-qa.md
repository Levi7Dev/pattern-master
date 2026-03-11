# 状态模式 — 面试 QA

---

## Q1：状态模式解决了什么问题？

**问题背景：**

对象行为随状态变化时，if-else 堆满每个方法：

```java
public void publish() {
    if ("待审核".equals(status)) {
        throw new IllegalStateException("待审核不能发布");
    } else if ("审核拒绝".equals(status)) {
        throw new IllegalStateException("已拒绝不能发布");
    } else if ("审核通过".equals(status)) {
        status = "已上线";
    } else if ("已上线".equals(status)) {
        throw new IllegalStateException("已发布不能重复发布");
    }
}
```

状态越多，每个方法越臃肿。新增一个状态要改所有方法，违反开闭原则。

**状态模式的做法：**

每个状态封装成一个类，只负责自己状态下的行为。Context 把操作委托给当前状态对象：

```java
// Context 不做任何判断，直接委托
public void publish() {
    state.publish(this);
}

// 每个状态类只关心自己的逻辑
public class ApprovedReview implements ReviewState {
    public void publish(ReviewContext ctx) {
        ctx.setState(new PublishedReview()); // 合法操作：切换状态
        System.out.println("视频发布成功");
    }
    public void approve(ReviewContext ctx) {
        throw new IllegalStateException("审核已通过，无需重复审核"); // 非法操作
    }
}
```

---

## Q2：状态模式和策略模式有什么区别？

两者结构非常相似（都是 Context 持有一个接口引用，委托给实现类），区别在**意图**和**谁来切换**：

| 对比项 | 状态模式 | 策略模式 |
|--------|---------|---------|
| 目的 | 根据状态改变行为 | 封装可互换的算法 |
| 切换时机 | 状态类内部自动切换 | 调用方主动切换 |
| 状态间关系 | 状态之间知道彼此（切换） | 策略之间互相独立 |
| 典型场景 | 订单状态机、审批流 | 支付方式、排序算法 |

**一句话：** 状态模式的"切换"由状态自己触发，策略模式的"切换"由调用方决定。

---

## Q3：非法状态操作应该抛异常还是打印提示？

**应该抛 `IllegalStateException`。**

非法的状态操作（如已发布的视频再次审核）是一种**编程错误**，调用方不应该在这种状态下调用这个方法。用异常来快速暴露问题，比静默打印更安全：

```java
public void approve(ReviewContext context) {
    throw new IllegalStateException("已发布，无法再次审核");
}
```

**为什么用 `IllegalStateException` 而不是 `IllegalArgumentException`：**

- `IllegalArgumentException`：传入的**参数**有问题
- `IllegalStateException`：**对象当前状态**不允许这个操作

状态模式的非法操作是状态问题，与参数无关，用 `IllegalStateException` 语义才准确。

---

## Q4：状态切换应该放在 Context 里还是状态类里？

**放在状态类里**（本项目的做法），是状态模式的标准实现。

```java
// 状态类内部切换：ApprovedReview 知道自己 publish 后变成 PublishedReview
public void publish(ReviewContext ctx) {
    ctx.setState(new PublishedReview());
}
```

**放在 Context 里的缺点：**
- Context 需要了解所有状态之间的转换关系，逻辑集中且膨胀
- 新增状态要改 Context，违反开闭原则

**放在状态类里的好处：**
- 每个状态类只负责自己能切换到哪里
- 新增状态只需新增一个类，Context 不用动

---

## Q5：状态模式在 Spring/实际项目中有哪些应用？

**订单状态机：**

电商系统的订单状态（待支付 → 已支付 → 已发货 → 已完成 → 已退款）本质上就是状态模式。业界常用的状态机框架：
- **Spring State Machine**：Spring 官方状态机框架，基于状态模式
- **COLA StateMachine**：阿里开源的轻量级状态机

**TCP 连接状态：**

TCP 的 CLOSED → LISTEN → SYN_SENT → ESTABLISHED → ... 就是一个经典状态机，每个状态下对事件的响应不同。

**工作流引擎：**

Activiti、Flowable 等工作流引擎的流程节点流转，底层也是状态机思想。

---

## Q6：状态模式有什么缺点？

1. **类数量增多**：每个状态对应一个类，状态多时类文件膨胀
2. **状态类之间存在耦合**：状态类需要知道切换到哪个状态（持有其他状态类的引用）
3. **初始状态和终态需要明确定义**，否则状态机行为不可预期

---

## 状态转换图

```
                    approve()
   ┌─────────────────────────────────────────┐
   │                                         ▼
┌──┴──────┐  approve()  ┌──────────┐  publish()  ┌───────────┐
│ 待审核   │────────────▶│ 审核通过  │────────────▶│  已上线   │
│Pending  │             │ Approved │             │ Published │
└──┬──────┘             └──────────┘             └───────────┘
   │
   │ reject()
   ▼
┌──────────┐  resubmit()
│ 审核拒绝  │──────────────▶ 回到 待审核
│ Rejected │
└──────────┘

非法操作一律抛出 IllegalStateException
```

---

## 架构设计

```
┌─────────────────────────────────────┐
│          ReviewContext              │
│  - state: ReviewState               │
│  + approve() → state.approve(this)  │
│  + reject()  → state.reject(this)   │
│  + publish() → state.publish(this)  │
│  + resubmit()→ state.resubmit(this) │
└──────────────┬──────────────────────┘
               │ 持有并切换
               ▼
     ┌─────────────────┐
     │   ReviewState   │  （状态接口）
     └────────┬────────┘
   ┌──────────┼──────────┬──────────┐
   ▼          ▼          ▼          ▼
┌───────┐ ┌────────┐ ┌────────┐ ┌─────────┐
│Pending│ │Approved│ │Rejected│ │Published│
│ ✅approve│ │✅publish│ │✅resubmit│ │全部非法 │
│ ✅reject │ │❌其余  │ │❌其余  │ │抛异常   │
│ ❌其余  │ │        │ │        │ │         │
└───────┘ └────────┘ └────────┘ └─────────┘
```

---

## 知识点速查

| 要点 | 说明 |
|------|------|
| 核心思想 | 将各状态的行为封装到独立类，消除 if-else 状态判断 |
| 状态切换位置 | 放在状态类内部，Context 只负责委托 |
| 非法操作异常类型 | `IllegalStateException`（状态问题），不是 `IllegalArgumentException` |
| vs 策略模式 | 状态模式自动切换，策略模式由调用方切换 |
| 主要缺点 | 状态多时类数量膨胀，状态类之间存在耦合 |
| 现实案例 | 订单状态机、TCP 连接、工作流引擎、Spring State Machine |
