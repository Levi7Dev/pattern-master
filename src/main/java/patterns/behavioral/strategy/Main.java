package patterns.behavioral.strategy;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        HashMap<String, String> map = new HashMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");

        String [] types = {"csv", "json", "excel"};
        for (String type : types) {
            FileCreator strategy = FileStrategyFactory.getStrategy(type);
            FileStrategyContext context = new FileStrategyContext(strategy);
            String s = context.executeStrategy(map);
            System.out.println(s);
        }
    }
}
