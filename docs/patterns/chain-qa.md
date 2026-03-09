# 责任链模式 — 面试 QA

---

## Q1：责任链模式解决了什么问题？

**问题背景：**

多个处理逻辑堆在一个方法里，用 if-else 判断该谁处理：

```java
public void approve(LeaveRequest request) {
    if (request.getDays() <= 1) {
        // 组长处理
    } else if (request.getDays() <= 3) {
        // 经理处理
    } else {
        // 总监处理
    }
}
```

新增层级必须修改原方法，所有逻辑耦合在一起，违反开闭原则。

**责任链的做法：**

每个处理者只负责自己的逻辑，处理不了就传给下一个。调用方只需把请求丢给链头：

```java
logFilter.setNext(blackFilter).setNext(limitFilter);
logFilter.apiFilter(request);  // 只管链头，不关心谁来处理
```

---

## Q2：怎么确定哪个节点是末端节点？

**末端节点 = 不调用 `next` 的节点。**

末端节点由业务逻辑决定，不是框架强制的。通常是链中最后一个有意义的处理者。

```java
// IpLimitFilter 是末端：无论拦截还是放行，都不调用 next
public void apiFilter(HttpRequest req) {
    if (req.getRequestCount() > LIMIT) {
        System.out.println("限流拦截");
        return;
    }
    System.out.println("请求通过");  // 链到此结束，不调用 next
}
```

**非末端节点必须做判空保护：**

```java
// 正确写法：任何非末端节点调用 next 前都要判空
if (next != null) {
    next.apiFilter(req);
}
```

不判空的后果：该节点被放到链尾时，`next` 为 `null`，直接 NPE。

---

## Q3：责任链中过滤器的顺序如何决定？

顺序由业务需求决定，不同顺序产生不同行为。

以本项目为例：`Log → BlackList → RateLimit`

| 顺序 | 行为 |
|------|------|
| Log 在最外层 | 所有请求都会被记录，包括被黑名单拦截的 |
| BlackList 在 Log 内层 | 黑名单命中后不往后传，RateLimit 不执行 |
| RateLimit 在链尾 | 通过黑名单后才做限流判断 |

如果 Log 放到链尾，黑名单和限流拦截的请求就不会有日志，排查时看不到这部分请求记录。

**原则：越通用、越需要全量记录的逻辑放越外层；越具体的业务拦截放越内层。**

---

## Q4：责任链和 if-else 的本质区别是什么？

| 对比项 | if-else | 责任链 |
|--------|---------|--------|
| 新增处理逻辑 | 修改原有方法 | 新增一个 Handler 类 |
| 调整处理顺序 | 修改原有代码 | 重新组装链 |
| 单个逻辑测试 | 难以隔离 | 每个 Handler 可单独测试 |
| 符合开闭原则 | ❌ | ✅ |
| 适用场景 | 逻辑少且稳定 | 逻辑多且可能扩展 |

---

## Q5：Servlet Filter 和 Spring Security 是怎么用责任链的？

**Servlet Filter 链：**

```
Request → Filter1 → Filter2 → Filter3 → Servlet
                    ↑ chain.doFilter(req, resp) 往下传
```

每个 Filter 调用 `chain.doFilter()` 把请求传给下一个，不调用就拦截。和手写责任链的区别是：Servlet 用 `FilterChain` 对象统一管理链的推进，而不是在 Handler 里直接持有 `next` 引用。

**Spring Security 过滤器链：**

Spring Security 本质是一条 `SecurityFilterChain`，由十几个内置 Filter 组成：

```
UsernamePasswordAuthenticationFilter
→ BasicAuthenticationFilter
→ ExceptionTranslationFilter
→ FilterSecurityInterceptor
→ ...
```

每个 Filter 负责一个安全关切点，顺序固定且可配置，新增自定义 Filter 插入指定位置即可。

---

## Q6：责任链有什么缺点？

1. **链条过长时性能下降**：请求需要遍历所有节点，节点越多开销越大
2. **调试困难**：请求在哪个节点被拦截不直观，需要逐节点排查
3. **不保证被处理**：如果所有节点都不处理，请求会静默丢失（需要加兜底节点）
4. **链的组装容易出错**：忘记 `setNext()` 或顺序错误时，行为不符合预期

---

## 架构设计

```
请求进入
   │
   ▼
┌────────────┐   日志记录后往下传
│ LogFilter  │──────────────────────────────┐
└────────────┘                              │
                                            ▼
                              ┌─────────────────────┐
                              │   BlackIpsFilter    │
                              │ IP 在黑名单 → 拦截   │
                              │ IP 不在    → 往下传  │
                              └──────────┬──────────┘
                                         │
                                         ▼
                              ┌─────────────────────┐
                              │   IpLimitFilter     │
                              │ 超过限流 → 拦截      │
                              │ 未超限   → 通过      │
                              └─────────────────────┘
                                    （末端节点）

抽象基类 ApiFilter：
- next 字段（下一个处理者）
- setNext() 支持链式组装，返回 next 本身
- 子类调用 next 前必须判空：if (next != null) next.apiFilter(req)
```

---

## 知识点速查

| 要点 | 说明 |
|------|------|
| 核心思想 | 请求沿链传递，每个节点决定处理还是往下传 |
| 末端节点判断 | 不调用 next 的节点就是末端，由业务逻辑决定 |
| next 判空 | 非末端节点调用 next 前必须判空，防止 NPE |
| 链的顺序 | 通用逻辑（日志）在外层，具体拦截在内层 |
| 主要缺点 | 链过长性能差、调试难、请求可能被静默丢弃 |
| 现实案例 | Servlet Filter、Spring Security 过滤器链、审批流、日志级别过滤 |
