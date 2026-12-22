package model.Billing;

import com.fasterxml.jackson.annotation.JsonIgnore;
import model.Core.Priceable;

public class InvoiceItem {
    private String description;
    private int quantity;
    private double unitPrice;

    public InvoiceItem() {
    }

    public InvoiceItem(String description, int quantity, double unitPrice) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description cannot be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Item quantity must be greater than 0.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.description = description.trim();
        this.quantity = quantity;
        this.unitPrice = roundMoney(unitPrice);
    }

    public static InvoiceItem fromPriceable(String description, Priceable item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Priceable item cannot be null.");
        }
        double totalCost = item.cost(quantity);
        if (totalCost < 0) {
            throw new IllegalStateException("Unable to price item (check stock availability).");
        }
        return new InvoiceItem(description, quantity, totalCost / quantity);
    }

    @JsonIgnore
    public double getAmount() {
        return roundMoney(quantity * unitPrice);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}