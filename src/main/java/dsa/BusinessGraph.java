package dsa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Graph example: distributor ID is connected to shopkeeper IDs.
public class BusinessGraph {
    private Map<Integer, List<Integer>> connections = new HashMap<>();

    public void connect(int distributorId, int shopkeeperId) {
        if (!connections.containsKey(distributorId)) {
            connections.put(distributorId, new ArrayList<>());
        }
        connections.get(distributorId).add(shopkeeperId);
    }

    public void show() {
        for (int distributorId : connections.keySet()) {
            System.out.println("Distributor " + distributorId +
                    " -> Shopkeepers " + connections.get(distributorId));
        }
    }
}
