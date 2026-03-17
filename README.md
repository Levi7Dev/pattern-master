# pattern-master

后端综合能力教学项目，面向有 Java 实战基础的工程师，系统性提升工程能力与面试竞争力。

---

## 模块概览

| 模块 | 内容 | 状态 |
|------|------|------|
| 模块 A | Java 设计模式（23 种，结合业务场景） | 进行中 |
| 模块 B | SQL 进阶（索引原理、事务、慢查询优化） | 待开始 |
| 模块 C | Redis 实战（五大数据类型、持久化、分布式锁） | 待开始 |
| 模块 D | Linux 常用命令（场景记忆 + 速查表） | 待开始 |

---

## 模块 A — Java 设计模式

### 学习阶段

**阶段一（基础）** — 已完成
> 掌握最常用的模式，能在业务代码里直接识别和运用

**阶段二（进阶）** — 已完成
> 理解 Spring / MyBatis 等框架内部的设计思想

**阶段三（高阶）** — 进行中
> 能做架构设计，能在 code review 里提出有深度的建议

### 进度表

| 序号 | 模式 | 分类 | 状态 | 文档 |
|------|------|------|------|------|
| 1 | 单例模式 | 创建型 | ✅ 已完成 | [singleton-qa.md](docs/patterns/singleton-qa.md) |
| 2 | 工厂方法模式 | 创建型 | ✅ 已完成 | [factory-qa.md](docs/patterns/factory-qa.md) |
| 3 | 抽象工厂模式 | 创建型 | 待开始 | - |
| 4 | 建造者模式 | 创建型 | ✅ 已完成 | [builder-qa.md](docs/patterns/builder-qa.md) |
| 5 | 原型模式 | 创建型 | 待开始 | - |
| 6 | 适配器模式 | 结构型 | 待开始 | - |
| 7 | 装饰器模式 | 结构型 | ✅ 已完成 | [decorator-qa.md](docs/patterns/decorator-qa.md) |
| 8 | 代理模式 | 结构型 | ✅ 已完成 | [proxy-qa.md](docs/patterns/proxy-qa.md) |
| 9 | 外观模式 | 结构型 | 待开始 | - |
| 10 | 桥接模式 | 结构型 | 待开始 | - |
| 11 | 组合模式 | 结构型 | ✅ 已完成 | [composite-qa.md](docs/patterns/composite-qa.md) |
| 12 | 享元模式 | 结构型 | 待开始 | - |
| 13 | 观察者模式 | 行为型 | ✅ 已完成 | [observer-qa.md](docs/patterns/observer-qa.md) |
| 14 | 策略模式 | 行为型 | ✅ 已完成 | [strategy-qa.md](docs/patterns/strategy-qa.md) |
| 15 | 模板方法模式 | 行为型 | ✅ 已完成 | [template-method-qa.md](docs/patterns/template-method-qa.md) |
| 16 | 责任链模式 | 行为型 | ✅ 已完成 | [chain-qa.md](docs/patterns/chain-qa.md) |
| 17 | 命令模式 | 行为型 | 待开始 | - |
| 18 | 状态模式 | 行为型 | ✅ 已完成 | [state-qa.md](docs/patterns/state-qa.md) |
| 19 | 中介者模式 | 行为型 | 待开始 | - |
| 20 | 备忘录模式 | 行为型 | 待开始 | - |

---

## 项目结构

```
pattern-master/
├── src/main/java/patterns/
│   ├── creational/              # 创建型
│   │   ├── singleton/           # 单例模式 — 配置管理器
│   │   ├── factory/             # 工厂方法模式 — 消息通知工厂
│   │   └── builder/             # 建造者模式 — 短信任务构建
│   ├── structural/              # 结构型
│   │   ├── decorator/           # 装饰器模式 — 数据查询增强
│   │   ├── proxy/               # 代理模式 — 积分服务代理
│   │   └── composite/           # 组合模式 — 组织架构薪资统计
│   └── behavioral/              # 行为型
│       ├── strategy/            # 策略模式 — 文件导出策略
│       ├── template/            # 模板方法模式 — 报表导出流程
│       ├── observer/            # 观察者模式 — 用户注册事件
│       ├── chain/               # 责任链模式 — API 请求过滤链
│       └── state/               # 状态模式 — 内容审核状态机
└── docs/
    └── patterns/                # 各模式 QA 文档
```

---

## 技术栈

- **语言**：Java 8+
- **构建工具**：Maven
- **核心依赖**：无第三方依赖，纯 Java 实现

---

## 文档说明

每个已完成的模式都对应 `docs/patterns/` 下的一份 QA 文档，内容包含：

- 一句话定义
- 解决的问题
- 角色说明与架构图
- 核心代码实现
- 与相似模式的对比
- 常见面试题与答案
