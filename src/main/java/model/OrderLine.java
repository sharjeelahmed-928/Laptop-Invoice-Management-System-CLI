package model;

import java.math.BigDecimal;

public class OrderLine {
    public int laptopId;
    public int quantity;
    public BigDecimal price;

    public OrderLine(int laptopId, int quantity, BigDecimal price) {
        this.laptopId = laptopId;
        this.quantity = quantity;
        this.price = price;
    }
}
