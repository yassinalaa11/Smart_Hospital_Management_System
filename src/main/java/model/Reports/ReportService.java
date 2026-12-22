package model.Reports;

import model.Billing.BillingService;
import model.Billing.Invoice;
import model.Billing.Payment;
import model.Enums.InvoiceStatus;
import model.Enums.PaymentType;
import model.Enums.Permissions;
import model.People.Staff;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportService {
    private final BillingService billingService;

    public ReportService(BillingService billingService) {
        if (billingService == null) {
            throw new IllegalArgumentException("BillingService cannot be null.");
        }
        this.billingService = billingService;
    }

    public BillingReport generateFullBillingReport(Staff accountant) {
        return generateBillingReport(accountant, null, null);
    }

    public BillingReport generateBillingReport(Staff accountant, LocalDate from, LocalDate to) {
        requireReportsPermission(accountant);
        validateDateRange(from, to);

        int totalInvoices = 0;
        int paidCount = 0;
        int partiallyPaidCount = 0;
        int unpaidCount = 0;
        double totalBilled = 0.0;
        double totalDiscounts = 0.0;
        double totalRevenue = 0.0;
        double totalUnpaidBalance = 0.0;

        Map<PaymentType, Double> revenueByType = new EnumMap<>(PaymentType.class);
        for (PaymentType type : PaymentType.values()) {
            revenueByType.put(type, 0.0);
        }
        Map<LocalDate, Double> dailyRevenue = new TreeMap<>();

        for (Invoice invoice : billingService.getAllInvoices()) {
            LocalDate invoiceDate = invoice.getCreatedAt() != null
                    ? invoice.getCreatedAt().toLocalDate()
                    : null;

            if (isWithinRange(invoiceDate, from, to)) {
                totalInvoices++;
                totalBilled += invoice.getTotal();
                totalDiscounts += invoice.getDiscount();
                totalUnpaidBalance += invoice.getRemainingBalance();

                switch (invoice.getStatus()) {
                    case PAID -> paidCount++;
                    case PARTIALLY_PAID -> partiallyPaidCount++;
                    case UNPAID -> unpaidCount++;
                }
            }

            // Revenue is counted by the actual date each payment was recorded
            for (Payment payment : invoice.getPayments()) {
                LocalDate paymentDate = payment.getPaymentDate() != null
                        ? payment.getPaymentDate().toLocalDate()
                        : null;

                if (isWithinRange(paymentDate, from, to)) {
                    double amount = payment.getAmount();
                    totalRevenue += amount;

                    PaymentType type = payment.getPaymentType();
                    revenueByType.put(type, roundMoney(revenueByType.get(type) + amount));

                    if (paymentDate != null) {
                        dailyRevenue.put(paymentDate,
                                roundMoney(dailyRevenue.getOrDefault(paymentDate, 0.0) + amount));
                    }
                }
            }
        }

        return new BillingReport(
                from, to,
                totalInvoices, paidCount, partiallyPaidCount, unpaidCount,
                totalBilled, totalDiscounts, totalRevenue, totalUnpaidBalance,
                revenueByType, dailyRevenue
        );
    }

    /**
     * Supports search, status filtering, date range, and sorting for the Reports GUI.
     */
    public List<Invoice> searchInvoices(Staff accountant, String query, InvoiceStatus status,
                                        LocalDate from, LocalDate to, boolean newestFirst) {
        requireReportsPermission(accountant);
        validateDateRange(from, to);

        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : billingService.getAllInvoices()) {
            if (status != null && invoice.getStatus() != status) {
                continue;
            }
            LocalDate invoiceDate = invoice.getCreatedAt() != null
                    ? invoice.getCreatedAt().toLocalDate()
                    : null;
            if (!isWithinRange(invoiceDate, from, to)) {
                continue;
            }
            if (!normalizedQuery.isEmpty() && !matchesQuery(invoice, normalizedQuery)) {
                continue;
            }
            result.add(invoice);
        }

        Comparator<Invoice> byDate = Comparator.comparing(
                Invoice::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())
        );
        result.sort(newestFirst ? byDate.reversed() : byDate);
        return result;
    }

    private boolean matchesQuery(Invoice invoice, String normalizedQuery) {
        String id = invoice.getInvoiceId() != null ? invoice.getInvoiceId().toLowerCase() : "";
        String patientId = invoice.getPatientId() != null ? invoice.getPatientId().toLowerCase() : "";
        String patientName = invoice.getPatientName() != null ? invoice.getPatientName().toLowerCase() : "";
        return id.contains(normalizedQuery)
                || patientId.contains(normalizedQuery)
                || patientName.contains(normalizedQuery);
    }

    private boolean isWithinRange(LocalDate date, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return true;
        }
        if (date == null) {
            return false;
        }
        if (from != null && date.isBefore(from)) {
            return false;
        }
        return to == null || !date.isAfter(to);
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
    }

    private void requireReportsPermission(Staff accountant) {
        if (accountant == null || !accountant.hasPermission(Permissions.Reports)) {
            throw new SecurityException("Unauthorized: Reports permission is required.");
        }
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}