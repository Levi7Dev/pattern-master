package patterns.structural.composite;

public class Employee implements OrgComponent{

    private final String name;
    private final double salary;

    public Employee(String name ,double salary) {
        this.name = name;
        this.salary = salary;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "员工:" + name + "  薪资:" + salary);
    }

    @Override
    public double getSalary() {
        return this.salary;
    }

    @Override
    public int getMemberCount() {
        return 1;
    }
}
