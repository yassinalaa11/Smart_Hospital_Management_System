package model.Billing;

import model.Connections.ConnectInvoices;
import model.Enums.InvoiceStatus;
import model.Enums.PaymentType;
import model.Enums.Permissions;
import model.People.Staff;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class BillingService {
    private final ConnectInvoices storage;
    private final List<Invoice> invoices;
    private int invoiceCounter;

    public BillingService() throws IOException {
        this.storage = new ConnectInvoices();
        this.invoices = new ArrayList<>(storage.read());
        this.invoiceCounter = findMaxInvoiceNumber();
    }

    public Invoice createInvoice(Staff accountant, String patientId, String patientName,
                                 List<InvoiceItem> items, DiscountStrategy discountStrategy) throws IOException {
        requireBillingPermission(accountant);

        double subtotal = 0.0;
        if (items != null) {
            for (InvoiceItem item : items) {
                if (item != null) {
                    subtotal += item.getAmount();
                }
            }
        }
        DiscountStrategy strategy = discountStrategy != null ? discountStrategy : new NoDiscountStrategy();
        double discount = strategy.calculateDiscount(subtotal);

        String invoiceId = generateInvoiceId();
        Invoice invoice = new Invoice(invoiceId, patientId, patientName, items, discount);

        invoices.add(invoice);
        try {
            save();
        } catch (IOException e) {
            invoices.remove(invoice); // rollback on save failure
            throw e;
        }
        return invoice;
    }

    /** Creates the consultation invoice as part of completing a visit. */
    public Invoice createVisitInvoice(String patientId, String patientName, int appointmentId,
                                      String serviceName, double price) throws IOException {
        String description = serviceName + " (Appointment #" + appointmentId + ")";
        for (Invoice invoice : invoices) {
            if (patientId.equals(invoice.getPatientId()) && invoice.getItems().stream()
                    .anyMatch(item -> description.equals(item.getDescription()))) {
                return invoice;
            }
        }
        Invoice invoice = new Invoice(generateInvoiceId(), patientId, patientName,
                List.of(new InvoiceItem(description, 1, price)), 0);
        invoices.add(invoice);
        try {
            save();
        } catch (IOException e) {
            invoices.remove(invoice);
            throw e;
        }
        return invoice;
    }

    public Payment recordPayment(Staff accountant, String invoiceId,
                                 double amount, PaymentType paymentType) throws IOException {
        requireBillingPermission(accountant);

        Invoice invoice = findById(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found: " + invoiceId);
        }

        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Payment payment = new Payment(paymentId, invoiceId, amount, paymentType, LocalDateTime.now());

        invoice.addPayment(payment);
        try {
            save();
        } catch (IOException e) {
            invoice.removePayment(payment); // rollback on save failure
            throw e;
        }
        return payment;
    }

    public Invoice applyDiscount(Staff accountant, String invoiceId,
                                 DiscountStrategy discountStrategy) throws IOException {
        requireBillingPermission(accountant);

        Invoice invoice = findById(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found: " + invoiceId);
        }

        double oldDiscount = invoice.getDiscount();
        DiscountStrategy strategy = discountStrategy != null ? discountStrategy : new NoDiscountStrategy();
        double newDiscount = strategy.calculateDiscount(invoice.getSubtotal());

        invoice.setDiscount(newDiscount);
        try {
            save();
        } catch (IOException e) {
            invoice.setDiscount(oldDiscount); // rollback on save failure
            throw e;
        }
        return invoice;
    }

    public Invoice findById(String invoiceId) {
        if (invoiceId == null || invoiceId.isBlank()) {
            return null;
        }
        for (Invoice invoice : invoices) {
            if (invoiceId.equals(invoice.getInvoiceId())) {
                return invoice;
            }
        }
        return null;
    }

    public List<Invoice> getAllInvoices() {
        return Collections.unmodifiableList(new ArrayList<>(invoices));
    }

    public List<Invoice> getInvoicesByPatient(String patientId) {
        List<Invoice> result = new ArrayList<>();
        for (Invoice invoice : invoices) {
            if (patientId != null && patientId.equals(invoice.getPatientId())) {
                result.add(invoice);
            }
        }
        return result;
    }

    public List<Invoice> getInvoicesByStatus(InvoiceStatus status) {
        List<Invoice> result = new ArrayList<>();
        for (Invoice invoice : invoices) {
            if (invoice.getStatus() == status) {
                result.add(invoice);
            }
        }
        return result;
    }

    public double getTotalRevenue() {
        double sum = 0.0;
        for (Invoice invoice : invoices) {
            sum += invoice.getPaidAmount();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public double getTotalUnpaidBalance() {
        double sum = 0.0;
        for (Invoice invoice : invoices) {
            sum += invoice.getRemainingBalance();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    private void requireBillingPermission(Staff accountant) {
        if (accountant == null || !accountant.hasPermission(Permissions.Billing)) {
            throw new SecurityException("Unauthorized: Billing permission is required.");
        }
    }

    private void save() throws IOException {
        storage.write(new ArrayList<>(invoices));
    }

    private String generateInvoiceId() {
        invoiceCounter++;
        return String.format("INV-%d-%04d", LocalDate.now().getYear(), invoiceCounter);
    }

    private int findMaxInvoiceNumber() {
        int max = 0;
        for (Invoice invoice : invoices) {
            String id = invoice.getInvoiceId();
            if (id != null && id.contains("-")) {
                String lastPart = id.substring(id.lastIndexOf('-') + 1);
                try {
                    max = Math.max(max, Integer.parseInt(lastPart));
                } catch (NumberFormatException ignored) {
                    // ignore non-standard IDs
                }
            }
        }
        return max;
    }
}
