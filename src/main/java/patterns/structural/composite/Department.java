package patterns.structural.composite;

import java.util.ArrayList;
import java.util.List;

public class Department implements OrgComponent{

    private final String name;

    private final List<OrgComponent> children = new ArrayList<>();

    public Department(String name) {
        this.name = name;
    }

    public void addOrg(OrgComponent org) {
        this.children.add(org);
    }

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
        for (OrgComponent child : children) {
            total += child.getSalary();
        }
        return total;
    }

    @Override
    public int getMemberCount() {
        int total = 0;
        for (OrgComponent child : children) {
            total += child.getMemberCount();
        }
        return total;
    }
}
