package patterns.behavioral.template;

public class InventoryReportExport extends DataExport{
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
        System.out.println("库存数据写文件");
    }

}
