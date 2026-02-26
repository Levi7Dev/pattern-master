# 模板方法模式（Template Method）

## 一、核心概念

在父类中定义算法的**骨架**（步骤顺序），将某些步骤的**具体实现**延迟到子类。子类可以重写特定步骤，但不能改变算法的整体结构。

> 体现"好莱坞原则"：**Don't call us, we'll call you.**
> 父类控制流程，子类等待被调用，不能反过来自己决定调用顺序。

---

## 二、架构设计

```
AbstractClass（抽象模板）
├── templateMethod() [final]   ← 流程骨架，不可被子类覆盖
│   ├── step1()                ← 公共步骤，父类直接实现
│   ├── step2()                ← 公共步骤，父类直接实现
│   ├── abstractStep3()        ← 抽象步骤，子类必须实现
│   └── if(hookStep4())        ← 钩子控制，子类可选覆盖
│       └── step4()            ← 条件步骤，父类实现
│
├── ConcreteClassA             ← 实现 abstractStep3，覆盖 hookStep4 返回 true
└── ConcreteClassB             ← 实现 abstractStep3，不覆盖钩子（默认 false）
```

---

## 三、三类方法的区别

| 方法类型 | 修饰符 | 子类是否必须实现 | 说明 |
|---------|--------|----------------|------|
| 模板方法 | `public final` | 不能覆盖 | 流程骨架，锁死顺序 |
| 抽象方法 | `protected abstract` | 必须实现 | 各子类有差异的步骤 |
| 钩子方法 | `protected`（有默认实现） | 可选覆盖 | 控制流程中的可选分支 |
| 公共方法 | `private` | 不能覆盖 | 所有子类共享的逻辑 |

---

## 四、钩子方法详解

钩子方法是模板方法模式的高级用法，核心作用：**让子类影响父类的流程，而不是覆盖流程**。

```java
// 父类
public final void export() {
    checkPermission();
    queryData();
    processData();
    writeFile();
    if (needUploadOss()) {    // 钩子控制可选步骤
        uploadToOss();
    }
}

// 钩子方法：默认不上传
protected boolean needUploadOss() {
    return false;
}
```

子类通过覆盖钩子方法的返回值，来影响父类流程中的分支走向。

**常见错误**：把钩子方法定义为 `abstract`，这会强制所有子类实现，失去"可选"的意义。

---

## 五、编码实现（报表导出场景）

### 抽象模板类

```java
public abstract class DataExport {

    // 模板方法：final 锁定流程
    public final void export() {
        checkPermission();
        queryData();
        processData();
        writeFile();
        if (needUploadOss()) {
            uploadToOss();
        }
    }

    // 公共步骤：所有报表共享
    private void checkPermission() {
        System.out.println("权限检查");
    }

    private void uploadToOss() {
        System.out.println("上传文件到 OSS");
    }

    // 抽象步骤：各报表必须实现
    protected abstract void queryData();
    protected abstract void processData();
    protected abstract void writeFile();

    // 钩子方法：默认不上传，子类按需覆盖
    protected boolean needUploadOss() {
        return false;
    }
}
```

### 具体子类：销售报表（需要上传 OSS）

```java
public class SalesReportExport extends DataExport {

    @Override
    protected void queryData() {
        System.out.println("查询销售数据");
    }

    @Override
    protected void processData() {
        System.out.println("处理销售数据");
    }

    @Override
    protected void writeFile() {
        System.out.println("销售数据写入文件");
    }

    @Override
    protected boolean needUploadOss() {
        return true;  // 销售报表需要上传 OSS
    }
}
```

### 具体子类：库存报表（不上传 OSS）

```java
public class InventoryReportExport extends DataExport {

    @Override
    protected void queryData() {
        System.out.println("查询库存数据");
    }

    @Override
    protected void processData() {
        System.out.println("处理库存数据");
    }

    @Override
    protected void writeFile() {
        System.out.println("库存数据写入文件");
    }

    // 不覆盖 needUploadOss()，使用父类默认值 false
}
```

---

## 六、现实框架中的体现

| 框架 / 类 | 模板方法 | 抽象步骤（子类实现）|
|-----------|---------|-----------------|
| Spring JdbcTemplate | `query()` | `RowMapper.mapRow()` |
| HttpServlet | `service()` | `doGet()` / `doPost()` |
| AbstractList | `addAll()` | `add()` / `get()` |
| Spring AbstractBeanFactory | `getBean()` | `createBean()` |

---

## 七、高频面试题

**Q1：模板方法模式和策略模式有什么区别？**

| 对比项 | 模板方法 | 策略模式 |
|--------|---------|---------|
| 实现方式 | 继承 | 组合 |
| 变化粒度 | 算法中的某些步骤 | 整个算法 |
| 扩展方式 | 子类覆盖特定步骤 | 运行时注入不同策略 |
| 适用场景 | 流程固定，步骤有差异 | 算法整体可替换 |

**Q2：为什么模板方法要用 `final` 修饰？**

防止子类覆盖流程骨架，破坏算法的整体结构。模板方法的价值在于"流程不变，步骤可变"，如果子类能随意覆盖模板方法，这个约束就失效了。

**Q3：钩子方法和抽象方法的区别？**

- 抽象方法：子类**必须**实现，代表"各子类一定有差异的步骤"
- 钩子方法：子类**可选**实现，有默认行为，代表"流程中可选的分支"

**Q4：模板方法模式违反哪个设计原则？**

违反"组合优于继承"原则。由于依赖继承，父子类耦合较紧，子类数量多时类层次复杂。策略模式用组合替代继承，更灵活，这是两者在设计上的核心取舍。

---

## 八、适用场景总结

✅ 适合用模板方法的场景：
- 多个类有**相同的执行流程**，只有部分步骤不同（如各类报表导出、各类数据同步）
- 框架定义流程，使用方只需实现扩展点（如 Spring 各种 Template）
- 需要强制约束子类遵循某个流程顺序

❌ 不适合的场景：
- 算法整体都需要替换 → 用策略模式
- 步骤之间没有固定顺序 → 用策略模式 + 工厂
- 类层次已经很深，不适合再加一层继承
