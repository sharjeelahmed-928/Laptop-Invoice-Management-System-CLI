package dsa;

import java.util.HashMap;

// HashMap example: laptop ID is the key and model is the value.
public class LaptopMap {
    private HashMap<Integer, String> laptops = new HashMap<>();

    public void add(int laptopId, String modelName) {
        laptops.put(laptopId, modelName);
    }

    public String find(int laptopId) {
        return laptops.get(laptopId);
    }
}
