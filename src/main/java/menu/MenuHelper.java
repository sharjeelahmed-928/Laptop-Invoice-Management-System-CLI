package menu;

import java.util.List;
import java.util.Map;

public class MenuHelper {
    public static void printResult(List<Map<String,Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Map<String,Object> row : rows) {
            for (String key : row.keySet()) System.out.print(key + ": " + row.get(key) + " | ");
            System.out.println();
        }
    }
}
