package model.Reports;

import model.Enums.PaymentType;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

public class BillingReport {
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final int totalInvoices;
    private final int paidCount;
    private final int partiallyPaidCount;
    private final int unpaidCount;
    private final double totalBilled;
    private final double totalDiscounts;
    private final double totalRevenue;
    private final double totalUnpaidBalance;
    private final Map<PaymentType, Double> revenueByPaymentType;
    private final Map<LocalDate, Double> dailyRevenue;

    public BillingReport(LocalDate fromDate, LocalDate toDate,
                         int totalInvoices, int paidCount, int partiallyPaidCount, int unpaidCount,
                         double totalBilled, double totalDiscounts, double totalRevenue, double totalUnpaidBalance,
                         Map<PaymentType, Double> revenueByPaymentType,
                         Map<LocalDate, Double> dailyRevenue) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.totalInvoices = totalInvoices;
        this.paidCount = paidCount;
        this.partiallyPaidCount = partiallyPaidCount;
        this.unpaidCount = unpaidCount;
        this.totalBilled = roundMoney(totalBilled);
        this.totalDiscounts = roundMoney(totalDiscounts);
        this.totalRevenue = roundMoney(totalRevenue);
        this.totalUnpaidBalance = roundMoney(totalUnpaidBalance);
        this.revenueByPaymentType = Collections.unmodifiableMap(new EnumMap<>(revenueByPaymentType));
        this.dailyRevenue = Collections.unmodifiableMap(new TreeMap<>(dailyRevenue));
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public int getTotalInvoices() {
        return totalInvoices;
    }

    public int getPaidCount() {
        return paidCount;
    }

    public int getPartiallyPaidCount() {
        return partiallyPaidCount;
    }

    public int getUnpaidCount() {
        return unpaidCount;
    }

    public double getTotalBilled() {
        return totalBilled;
    }

    public double getTotalDiscounts() {
        return totalDiscounts;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public double getTotalUnpaidBalance() {
        return totalUnpaidBalance;
    }

    public Map<PaymentType, Double> getRevenueByPaymentType() {
        return revenueByPaymentType;
    }

    public Map<LocalDate, Double> getDailyRevenue() {
        return dailyRevenue;
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}