package patterns.structural.decorator;

public abstract class AbstractDecorator implements IDataQuery{

    protected final IDataQuery wrapped;

    public AbstractDecorator(IDataQuery wrapped) {
        this.wrapped = wrapped;
    }
}
