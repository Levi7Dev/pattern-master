package patterns.behavioral.template;

public class SalesReportExport extends DataExport{
    @Override
    protected void queryData() {
        System.out.println("查询销售数据..");
    }

    @Override
    protected void processData() {
        System.out.println("处理销售数据..");
    }

    @Override
    protected void writeFile() {
        System.out.println("销售数据写入文件..");
    }

    @Override
    protected boolean needUploadOss() {
        return true;
    }
}
