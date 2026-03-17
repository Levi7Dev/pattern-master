# 组合模式（Composite Pattern）

## 一句话定义
将对象组合成树形结构，使客户端对单个对象和对象组合的使用方式一致。

## 解决什么问题
- 客户端需要用 instanceof 区分叶节点和容器节点，耦合严重
- 递归逻辑散落在调用方，难以复用
- 新增节点类型需要修改调用方代码，违反开闭原则

## 三个角色

| 角色 | 说明 |
|------|------|
| Component（组件接口） | 统一接口，叶节点和容器节点都实现它 |
| Leaf（叶节点） | 没有子节点，直接实现操作 |
| Composite（容器节点） | 维护子节点列表，操作委托给子节点递归处理 |

## 架构图

```
        «interface»
        OrgComponent
        + print(indent)
        + getSalary()
        + getMemberCount()
              △
    __________|__________
    |                    |
  Employee           Department
(叶节点)            (容器节点)
- name               - name
- salary             - children: List<OrgComponent>
                     + addOrg(OrgComponent)
                     + getSalary() → 遍历递归求和
                     + getMemberCount() → 遍历递归求和
```

## 核心实现

```java
// 统一接口
public interface OrgComponent {
    void print(String indent);
    double getSalary();
    int getMemberCount();
}

// 叶节点：自己处理，不递归
public class Employee implements OrgComponent {
    private final String name;
    private final double salary;

    @Override
    public void print(String indent) {
        System.out.println(indent + "员工:" + name + "  薪资:" + salary);
    }

    @Override
    public double getSalary() { return salary; }

    @Override
    public int getMemberCount() { return 1; }
}

// 容器节点：委托给子节点递归处理
public class Department implements OrgComponent {
    private final String name;
    private final List<OrgComponent> children = new ArrayList<>();

    public void addOrg(OrgComponent org) { children.add(org); }

    @Override
    public void print(String indent) {
        System.out.println(indent + "部门:" + name);
        for (OrgComponent child : children) {
            child.print(indent + "    ");
        }
    }

    @Override
    public double getSalary() {
        double total = 0.0;
        for (OrgComponent child : children) total += child.getSalary();
        return total;
    }

    @Override
    public int getMemberCount() {
        int total = 0;
        for (OrgComponent child : children) total += child.getMemberCount();
        return total;
    }
}
```

## 打印缩进原理
- `print(String indent)` 是接口方法，每个节点都实现
- Department 打印自己，再把 `indent + "    "` 传给每个子节点
- Employee 是叶节点，直接打印，不递归
- 调用入口传空字符串：`root.print("")`

## 关键设计原则
- **行为内聚**：每个节点自己知道怎么处理操作，调用方无需 instanceof 判断
- **递归自洽**：容器节点委托给子节点，子节点自己处理，形成统一的递归结构
- **开闭原则**：新增节点类型只需实现接口，调用方代码不需要改动

## 现实场景
- 文件系统（文件/文件夹）
- 菜单系统（菜单项/子菜单）
- 组织架构（员工/部门）
- 前端组件树（React/Vue DOM 树）
- 权限系统（权限点/权限组）

## 与其他模式的区别

| 对比 | 组合模式 | 装饰器模式 |
|------|---------|-----------|
| 目的 | 树形结构，统一处理叶/容器 | 动态增强单个对象的职责 |
| 结构 | 一对多（容器有多个子节点） | 一对一（装饰器包装一个对象） |
| 场景 | 文件系统、组织架构 | IO 流、权限校验包装 |

## 常见面试题

**Q：组合模式和递归有什么关系？**
A：组合模式天然适合递归。容器节点的操作委托给子节点，子节点如果也是容器就继续递归，直到叶节点终止。组合模式把递归逻辑封装在节点内部，调用方只需调用根节点的方法。

**Q：组合模式的接口是否应该包含 add/remove 方法？**
A：有两种流派。透明模式：接口包含 add/remove，叶节点实现时抛异常，客户端统一使用接口，但叶节点实现不自然。安全模式：接口只包含业务方法，add/remove 只在容器类上定义，类型安全但客户端需要区分类型。实际项目中安全模式更常见。

**Q：什么时候选组合模式？**
A：当你的数据天然是树形结构，且希望对叶节点和容器节点的操作方式一致时使用。判断标准：能否用"部分-整体"关系描述你的数据结构。
