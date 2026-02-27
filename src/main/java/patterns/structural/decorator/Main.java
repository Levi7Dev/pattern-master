package patterns.structural.decorator;

public class Main {

    public static void main(String[] args) {
        IDataQuery query = new CacheDecorator(
          new StatisticDecorator(
                  new DataQueryService()));

        query.query("111");

        query.query("111");
    }

}
