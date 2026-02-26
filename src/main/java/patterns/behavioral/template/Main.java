package patterns.behavioral.template;

public class Main {

    public static void main(String[] args) {
        SalesReportExport excelExport = new SalesReportExport();
        excelExport.export();

        System.out.println("=======");

        InventoryReportExport csvExport = new InventoryReportExport();
        csvExport.export();
    }
}
