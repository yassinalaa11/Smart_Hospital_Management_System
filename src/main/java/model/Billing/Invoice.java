package model.Billing;

import com.fasterxml.jackson.annotation.JsonIgnore;
import model.Enums.InvoiceStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Invoice {
    private String invoiceId;
    private String patientId;
    private String patientName;
    private LocalDateTime createdAt;
    private List<InvoiceItem> items = new ArrayList<>();
    private double discount;
    private List<Payment> payments = new ArrayList<>();
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    public Invoice() {
    }

    public Invoice(String invoiceId, String patientId, String patientName,
                   List<InvoiceItem> items, double discount) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID cannot be blank.");
        }
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID cannot be blank.");
        }
        if (patientName == null || patientName.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be blank.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Invoice must contain at least one item.");
        }
        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.patientName = patientName.trim();
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>(items);
        setDiscount(discount);
        updateStatus();
    }

    @JsonIgnore
    public double getSubtotal() {
        double sum = 0.0;
        for (InvoiceItem item : items) {
            sum += item.getAmount();
        }
        return roundMoney(sum);
    }

    @JsonIgnore
    public double getTotal() {
        return roundMoney(Math.max(0.0, getSubtotal() - discount));
    }

    @JsonIgnore
    public double getPaidAmount() {
        double sum = 0.0;
        for (Payment payment : payments) {
            sum += payment.getAmount();
        }
        return roundMoney(sum);
    }

    @JsonIgnore
    public double getRemainingBalance() {
        return roundMoney(Math.max(0.0, getTotal() - getPaidAmount()));
    }

    public void addItem(InvoiceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Invoice item cannot be null.");
        }
        items.add(item);
        updateStatus();
    }

    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }
        if (!invoiceId.equals(payment.getInvoiceId())) {
            throw new IllegalArgumentException("Payment invoice ID does not match this invoice.");
        }
        if (payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0.");
        }
        if (status == InvoiceStatus.PAID) {
            throw new IllegalStateException("Invoice is already fully paid.");
        }
        double remaining = getRemainingBalance();
        if (roundMoney(payment.getAmount()) > remaining) {
            throw new IllegalArgumentException(
                    String.format("Payment (%.2f) exceeds remaining balance (%.2f).",
                            payment.getAmount(), remaining)
            );
        }
        payments.add(payment);
        updateStatus();
    }

    public void removePayment(Payment payment) {
        if (payment != null) {
            payments.remove(payment);
            updateStatus();
        }
    }

    public void updateStatus() {
        double total = getTotal();
        double paid = getPaidAmount();
        if (paid <= 0.0) {
            this.status = InvoiceStatus.UNPAID;
        } else if (roundMoney(paid) >= roundMoney(total)) {
            this.status = InvoiceStatus.PAID;
        } else {
            this.status = InvoiceStatus.PARTIALLY_PAID;
        }
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        updateStatus();
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        if (discount < 0) {
            throw new IllegalArgumentException("Discount cannot be negative.");
        }
        if (discount > getSubtotal() && !items.isEmpty()) {
            throw new IllegalArgumentException("Discount cannot exceed subtotal.");
        }
        this.discount = roundMoney(discount);
        updateStatus();
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(new ArrayList<>(payments));
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments != null ? new ArrayList<>(payments) : new ArrayList<>();
        updateStatus();
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status != null ? status : InvoiceStatus.UNPAID;
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}