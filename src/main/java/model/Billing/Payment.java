package model.Billing;

import model.Enums.PaymentType;

import java.time.LocalDateTime;

public class Payment {
    private String paymentId;
    private String invoiceId;
    private double amount;
    private PaymentType paymentType;
    private LocalDateTime paymentDate;

    public Payment() {
    }

    public Payment(String paymentId, String invoiceId, double amount,
                   PaymentType paymentType, LocalDateTime paymentDate) {
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment ID cannot be blank.");
        }
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID cannot be blank.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0.");
        }
        if (paymentType == null) {
            throw new IllegalArgumentException("Payment type is required.");
        }
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.paymentType = paymentType;
        this.paymentDate = paymentDate != null ? paymentDate : LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
}