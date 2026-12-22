package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import model.Manager.Manager;
import model.Billing.Invoice;
import model.Enums.InvoiceStatus;
import model.Enums.PaymentType;
import model.Reports.BillingReport;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReportsController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter CHART_DATE_FMT = DateTimeFormatter.ofPattern("MM-dd");

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Label feedbackLabel;

    @FXML private Label totalRevenueLabel;
    @FXML private Label totalBilledLabel;
    @FXML private Label unpaidBalanceLabel;
    @FXML private Label totalDiscountsLabel;
    @FXML private Label invoiceCountLabel;
    @FXML private Label statusBreakdownLabel;

    @FXML private BarChart<String, Number> dailyRevenueChart;
    @FXML private PieChart paymentTypeChart;

    @FXML private TableView<Invoice> invoicesTable;
    @FXML private TableColumn<Invoice, String> idColumn;
    @FXML private TableColumn<Invoice, String> patientColumn;
    @FXML private TableColumn<Invoice, String> dateColumn;
    @FXML private TableColumn<Invoice, String> totalColumn;
    @FXML private TableColumn<Invoice, String> paidColumn;
    @FXML private TableColumn<Invoice, String> remainingColumn;
    @FXML private TableColumn<Invoice, String> statusColumn;

    private final Manager manager = Ui.manager();

    @FXML
    public void initialize() {
        statusFilterCombo.setItems(FXCollections.observableArrayList(
                "All Statuses", "UNPAID", "PARTIALLY_PAID", "PAID"
        ));
        statusFilterCombo.getSelectionModel().selectFirst();

        sortCombo.setItems(FXCollections.observableArrayList("Newest First", "Oldest First"));
        sortCombo.getSelectionModel().selectFirst();

        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getInvoiceId()));
        patientColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPatientName() + " (" + data.getValue().getPatientId() + ")"
        ));
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCreatedAt() != null
                        ? data.getValue().getCreatedAt().format(DATE_FMT)
                        : ""
        ));
        totalColumn.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getTotal())));
        paidColumn.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getPaidAmount())));
        remainingColumn.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getRemainingBalance())));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus().name().replace('_', ' ')
        ));

        invoicesTable.setPlaceholder(new Label("No invoices match the selected filters."));
        refreshReport();
    }

    @FXML
    private void handleApplyFilters() {
        refreshReport();
    }

    @FXML
    private void handleResetFilters() {
        searchField.clear();
        statusFilterCombo.getSelectionModel().selectFirst();
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        sortCombo.getSelectionModel().selectFirst();
        refreshReport();
    }

    private void refreshReport() {
        feedbackLabel.setText("");

        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();
        InvoiceStatus status = parseSelectedStatus();
        boolean newestFirst = "Newest First".equals(sortCombo.getValue());

        try {
            BillingReport report = manager.getBillingReport(from, to);
            updateKpiCards(report);
            updateCharts(report);

            List<Invoice> filtered = manager.searchReportInvoices(searchField.getText(), status, from, to, newestFirst
            );
            invoicesTable.setItems(FXCollections.observableArrayList(filtered));
        } catch (IllegalArgumentException | SecurityException e) {
            feedbackLabel.setText(e.getMessage());
        }
    }

    private void updateKpiCards(BillingReport report) {
        totalRevenueLabel.setText(formatMoney(report.getTotalRevenue()));
        totalBilledLabel.setText(formatMoney(report.getTotalBilled()));
        unpaidBalanceLabel.setText(formatMoney(report.getTotalUnpaidBalance()));
        totalDiscountsLabel.setText(formatMoney(report.getTotalDiscounts()));
        invoiceCountLabel.setText(String.valueOf(report.getTotalInvoices()));
        statusBreakdownLabel.setText(String.format(
                "Paid: %d • Partial: %d • Unpaid: %d",
                report.getPaidCount(), report.getPartiallyPaidCount(), report.getUnpaidCount()
        ));
    }

    private void updateCharts(BillingReport report) {
        // Daily Revenue BarChart
        dailyRevenueChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<LocalDate, Double> entry : report.getDailyRevenue().entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().format(CHART_DATE_FMT), entry.getValue()));
        }
        dailyRevenueChart.getData().add(series);

        // Revenue by Payment Type PieChart
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Map.Entry<PaymentType, Double> entry : report.getRevenueByPaymentType().entrySet()) {
            if (entry.getValue() > 0) {
                pieData.add(new PieChart.Data(
                        entry.getKey().name() + " (" + formatMoney(entry.getValue()) + ")",
                        entry.getValue()
                ));
            }
        }
        paymentTypeChart.setData(pieData);
    }

    private InvoiceStatus parseSelectedStatus() {
        String selected = statusFilterCombo.getValue();
        if (selected == null || selected.equals("All Statuses")) {
            return null;
        }
        return InvoiceStatus.valueOf(selected);
    }

    private String formatMoney(double value) {
        return String.format("EGP %.2f", value);
    }
}