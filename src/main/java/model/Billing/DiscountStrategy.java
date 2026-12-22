package model.Billing;

public interface DiscountStrategy {
    double calculateDiscount(double subtotal);
}