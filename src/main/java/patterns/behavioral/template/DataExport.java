package patterns.behavioral.template;

public abstract class DataExport {

    // final修饰是模板方法的核心，相当于定义好了骨架，子类不允许再修改了
    public final void export() {
        checkPermission();
        queryData();
        processData();
        writeFile();
        if (needUploadOss()) {
            uploadToOss();
        }
    }

    private void checkPermission() {
        System.out.println("权限检查");
    }

    protected abstract void queryData();

    protected abstract void processData();

    protected abstract void writeFile();

    protected  boolean needUploadOss() {
        return false;
    }

    private void uploadToOss() {
        System.out.println("上传文件");
    }
}
