package dsa;

import java.util.Arrays;

// Simple Array example for invoice calculations.
public class InvoiceArray {
    private double[] amounts = new double[5];
    private int size = 0;

    public void add(double amount) {
        if (size == amounts.length) {
            amounts = Arrays.copyOf(amounts, amounts.length * 2);
        }
        amounts[size] = amount;
        size++;
    }

    public double getTotal() {
        double total = 0;
        for (int i = 0; i < size; i++) {
            total = total + amounts[i];
        }
        return total;
    }
}
