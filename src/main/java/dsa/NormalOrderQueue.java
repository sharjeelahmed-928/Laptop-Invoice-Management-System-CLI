package dsa;

import java.util.LinkedList;
import java.util.Queue;

// Queue example: first order added is first order removed.
public class NormalOrderQueue {
    private Queue<Integer> orders = new LinkedList<>();

    public void add(int orderId) {
        orders.add(orderId);
    }

    public Integer next() {
        return orders.poll();
    }
}
