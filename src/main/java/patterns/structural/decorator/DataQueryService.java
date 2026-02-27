package patterns.structural.decorator;

public class DataQueryService implements IDataQuery{

    @Override
    public User query(String userId) {
        return new User(userId, "li");
    }


}
