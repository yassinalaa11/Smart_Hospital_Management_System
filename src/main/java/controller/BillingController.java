package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.Manager.Manager;
import model.Billing.*;
import model.Enums.InvoiceStatus;
import model.Enums.PaymentType;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BillingController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    @FXML private TextField searchField;
    @FXML private ListView<Invoice> invoiceListView;

    @FXML private Label invoiceIdLabel;
    @FXML private Label patientInfoLabel;
    @FXML private Label statusBadge;

    @FXML private TableView<InvoiceItem> itemsTable;
    @FXML private TableColumn<InvoiceItem, String> descColumn;
    @FXML private TableColumn<InvoiceItem, String> qtyColumn;
    @FXML private TableColumn<InvoiceItem, String> unitPriceColumn;
    @FXML private TableColumn<InvoiceItem, String> amountColumn;

    @FXML private Label subtotalLabel;
    @FXML private Label discountLabel;
    @FXML private Label totalLabel;
    @FXML private Label paidLabel;
    @FXML private Label remainingLabel;

    @FXML private TextField paymentAmountField;
    @FXML private ComboBox<PaymentType> paymentTypeCombo;
    @FXML private Button processPaymentButton;
    @FXML private Label feedbackLabel;

    @FXML private ListView<String> paymentHistoryList;

    private final Manager manager = Ui.manager();
    private Invoice selectedInvoice;
    private final ObservableList<Invoice> displayedInvoices = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        paymentTypeCombo.setItems(FXCollections.observableArrayList(PaymentType.values()));
        paymentTypeCombo.getSelectionModel().select(PaymentType.CASH);

        descColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
        qtyColumn.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getQuantity())));
        unitPriceColumn.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getUnitPrice())));
        amountColumn.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getAmount())));

        itemsTable.setPlaceholder(new Label("No items to display."));
        paymentHistoryList.setPlaceholder(new Label("No payments recorded yet."));

        invoiceListView.setItems(displayedInvoices);
        invoiceListView.setPlaceholder(new Label("No invoices found."));
        invoiceListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Invoice inv, boolean empty) {
                super.updateItem(inv, empty);
                if (empty || inv == null) {
                    setText(null);
                } else {
                    setText(inv.getInvoiceId() + " • " + inv.getPatientName() + "\n" + inv.getStatus());
                }
            }
        });

        invoiceListView.getSelectionModel().selectedItemProperty().addListener((obs, oldInv, newInv) -> {
            selectedInvoice = newInv;
            displayInvoice(newInv);
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshInvoiceList(newVal));
        displayInvoice(null);
        refreshInvoiceList("");
        invoiceListView.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleProcessPayment() {
        if (selectedInvoice == null) {
            showFeedback("Please select an invoice first.", true);
            return;
        }
        try {
            String id = selectedInvoice.getInvoiceId();
            Payment payment = manager.processPayment(id, paymentAmountField.getText(), paymentTypeCombo.getValue());
            paymentAmountField.clear();
            displayInvoice(manager.getInvoice(id));
            invoiceListView.refresh();
            showFeedback("Payment of " + formatMoney(payment.getAmount()) + " recorded successfully.", false);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            showFeedback(e.getMessage(), true);
        } catch (IOException e) {
            showFeedback("Failed to save payment: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleNewInvoice() {
        Dialog<Invoice> dialog = new Dialog<>();
        dialog.setTitle("Create New Invoice");
        dialog.setHeaderText("Enter patient details, line items, and optional discount.");
        ButtonType createBtn = new ButtonType("Create Invoice", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        TextField patientIdField = new TextField();
        patientIdField.setPromptText("e.g., P-1001");
        TextField patientNameField = new TextField();
        patientNameField.setPromptText("e.g., Mona Hassan");

        TextField itemDescField = new TextField();
        itemDescField.setPromptText("e.g., Consultation Fee");
        TextField itemQtyField = new TextField("1");
        TextField itemPriceField = new TextField();
        itemPriceField.setPromptText("e.g., 250");

        ComboBox<String> discountTypeBox = new ComboBox<>(
                FXCollections.observableArrayList("None", "Percentage (%)", "Fixed Amount (EGP)")
        );
        discountTypeBox.getSelectionModel().selectFirst();
        TextField discountValueField = new TextField("0");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Patient ID:"), patientIdField);
        grid.addRow(1, new Label("Patient Name:"), patientNameField);
        grid.addRow(2, new Label("Item Description:"), itemDescField);
        grid.addRow(3, new Label("Quantity:"), itemQtyField);
        grid.addRow(4, new Label("Unit Price (EGP):"), itemPriceField);
        grid.addRow(5, new Label("Discount Type:"), discountTypeBox);
        grid.addRow(6, new Label("Discount Value:"), discountValueField);

        dialog.getDialogPane().setContent(new VBox(grid));

        dialog.setResultConverter(button -> {
            if (button != createBtn) {
                return null;
            }
            try {
                InvoiceItem item = manager.makeInvoiceItem(itemDescField.getText(), itemQtyField.getText(),
                        itemPriceField.getText());
                Manager.DiscountType type = switch (discountTypeBox.getValue()) {
                    case "Percentage (%)" -> Manager.DiscountType.PERCENTAGE;
                    case "Fixed Amount (EGP)" -> Manager.DiscountType.FIXED;
                    default -> Manager.DiscountType.NONE;
                };
                return manager.createInvoice(patientIdField.getText().trim(), patientNameField.getText().trim(),
                        List.of(item), type, discountValueField.getText());
            } catch (IllegalArgumentException | SecurityException e) {
                showAlert("Validation Error", e.getMessage());
                return null;
            } catch (IOException e) {
                showAlert("Save Error", "Could not save invoice: " + e.getMessage());
                return null;
            }
        });

        Optional<Invoice> result = dialog.showAndWait();
        result.ifPresent(created -> {
            refreshInvoiceList(searchField.getText());
            invoiceListView.getSelectionModel().select(created);
            showFeedback("Created invoice " + created.getInvoiceId(), false);
        });
    }

    private void refreshInvoiceList(String query) {
        Ui.run(() -> displayedInvoices.setAll(manager.searchInvoices(query)));
    }

    private void displayInvoice(Invoice inv) {
        if (inv == null) {
            invoiceIdLabel.setText("Select an Invoice");
            patientInfoLabel.setText("No invoice selected");
            statusBadge.setText("—");
            statusBadge.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #334155; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 5 12;");
            itemsTable.setItems(FXCollections.observableArrayList());
            paymentHistoryList.setItems(FXCollections.observableArrayList());
            subtotalLabel.setText("EGP 0.00");
            discountLabel.setText("EGP 0.00");
            totalLabel.setText("EGP 0.00");
            paidLabel.setText("EGP 0.00");
            remainingLabel.setText("EGP 0.00");
            processPaymentButton.setDisable(true);
            return;
        }

        invoiceIdLabel.setText("Invoice " + inv.getInvoiceId());
        String dateText = inv.getCreatedAt() != null ? inv.getCreatedAt().format(DATE_FMT) : "";
        patientInfoLabel.setText(inv.getPatientName() + " • " + inv.getPatientId() + " • " + dateText);
        updateStatusBadge(inv.getStatus());

        itemsTable.setItems(FXCollections.observableArrayList(inv.getItems()));
        subtotalLabel.setText(formatMoney(inv.getSubtotal()));
        discountLabel.setText(formatMoney(inv.getDiscount()));
        totalLabel.setText(formatMoney(inv.getTotal()));
        paidLabel.setText(formatMoney(inv.getPaidAmount()));
        remainingLabel.setText(formatMoney(inv.getRemainingBalance()));

        ObservableList<String> history = FXCollections.observableArrayList();
        for (Payment p : inv.getPayments()) {
            String pDate = p.getPaymentDate() != null ? p.getPaymentDate().format(DATE_TIME_FMT) : "";
            history.add(pDate + " • " + formatMoney(p.getAmount()) + " • " + p.getPaymentType());
        }
        paymentHistoryList.setItems(history);
        processPaymentButton.setDisable(inv.getStatus() == InvoiceStatus.PAID);
    }

    private void updateStatusBadge(InvoiceStatus status) {
        String text = status.name().replace('_', ' ');
        String style = switch (status) {
            case PAID -> "-fx-background-color: #DCFCE7; -fx-text-fill: #166534;";
            case PARTIALLY_PAID -> "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;";
            case UNPAID -> "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;";
        };
        statusBadge.setText(text);
        statusBadge.setStyle(style + " -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 5 12;");
    }

    private void showFeedback(String message, boolean error) {
        feedbackLabel.setText(message);
        feedbackLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (error ? "#B91C1C;" : "#15803D;"));
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private String formatMoney(double value) {
        return String.format("EGP %.2f", value);
    }
}