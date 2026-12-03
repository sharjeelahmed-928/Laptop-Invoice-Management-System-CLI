package dsa;

import java.util.PriorityQueue;

// PriorityQueue example for urgent orders.
public class UrgentOrderQueue {
    private PriorityQueue<Integer> orders = new PriorityQueue<>();

    public void add(int orderId) {
        orders.add(orderId);
    }

    public Integer next() {
        return orders.poll();
    }
}
