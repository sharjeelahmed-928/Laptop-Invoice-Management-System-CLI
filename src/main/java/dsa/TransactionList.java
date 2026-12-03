package dsa;

import java.util.LinkedList;

// LinkedList example for recent transactions.
public class TransactionList {
    private LinkedList<String> transactions = new LinkedList<>();

    public void add(String transaction) {
        transactions.addFirst(transaction);
        if (transactions.size() > 10) {
            transactions.removeLast();
        }
    }

    public void show() {
        for (String transaction : transactions) {
            System.out.println(transaction);
        }
    }
}
