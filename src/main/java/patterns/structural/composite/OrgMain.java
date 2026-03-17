package patterns.structural.composite;

public class OrgMain {
    public static void main(String[] args) {
        Department departmentA = new Department("A");
        OrgComponent emp1 = new Employee("张三", 10);
        OrgComponent emp2 = new Employee("李四", 20);
        departmentA.addOrg(emp1);
        departmentA.addOrg(emp2);


        Department departmentB = new Department("B");
        OrgComponent emp3 = new Employee("张三2", 100);
        OrgComponent emp4 = new Employee("李四2", 200);
        departmentB.addOrg(emp3);
        departmentB.addOrg(emp4);

        Department root = new Department("root");
        root.addOrg(departmentA);
        root.addOrg(departmentB);

        root.print("");
        System.out.println("总人数: " + root.getMemberCount());
        System.out.println("总薪资: " + root.getSalary());

    }
}
