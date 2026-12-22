package controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Core.Medication;
import model.Core.Prescription;
import model.Enums.Permissions;
import model.Manager.Manager;

import java.util.List;

public class PharmacyController {
    @FXML private Button addButton, dispenseButton;
    @FXML private TextField searchField;
    @FXML private TableView<Medication> medicationTable;
    @FXML private TableColumn<Medication, String> nameColumn, categoryColumn, stockColumn, reorderColumn,
            priceColumn, statusColumn;
    @FXML private TableColumn<Medication, Medication> actionsColumn;

    private final Manager manager = Ui.manager();

    @FXML
    public void initialize() {
        categoryColumn.setVisible(false);   // the backend has no category or reorder level
        reorderColumn.setVisible(false);
        Ui.show(addButton, manager.can(Permissions.Pharmacy));
        Ui.show(dispenseButton, manager.can(Permissions.Pharmacy));
        Ui.column(nameColumn, Medication::getName);
        Ui.column(stockColumn, m -> String.valueOf(m.getCount()));
        Ui.column(priceColumn, m -> Ui.money(m.getCost()));
        Ui.column(statusColumn, m -> m.getCount() > 0 ? "In stock" : "Out of stock");
        actionsColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        actionsColumn.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Medication m, boolean empty) {
                super.updateItem(m, empty);
                if (empty || m == null) {
                    setGraphic(null);
                    return;
                }
                Button restock = new Button("Restock");
                restock.setOnAction(e -> restock(m));
                setGraphic(restock);
            }
        });
        searchField.textProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void refresh() {
        Ui.run(() -> {
            String q = searchField.getText().trim().toLowerCase();
            medicationTable.setItems(FXCollections.observableArrayList(manager.getMedications().stream()
                    .filter(m -> m.getName().toLowerCase().contains(q)).toList()));
            medicationTable.refresh();
        });
    }

    private void restock(Medication m) {
        TextField quantity = new TextField();
        if (Ui.form("Restock " + m.getName(), "Add", Ui.grid("Quantity to add:", quantity),
                () -> manager.restockMedication(m.getName(), quantity.getText()))) refresh();
    }

    @FXML
    private void handleAdd() {
        TextField name = new TextField(), price = new TextField(), stock = new TextField("0");
        if (Ui.form("Add Medication", "Add", Ui.grid("Name:", name, "Unit price:", price, "Stock:", stock),
                () -> manager.addMedication(name.getText(), price.getText(), stock.getText()))) refresh();
    }

    @FXML
    private void handleDispense() {
        Ui.run(() -> {
            List<Prescription> pending = manager.getPendingPrescriptions();
            if (pending.isEmpty()) {
                Ui.info("Dispense", "There are no pending prescriptions.");
                return;
            }
            Prescription next = pending.get(0);
            String lines = String.join("\n", next.getItems().stream().map(Object::toString).toList());
            if (!Ui.confirm("Dispense to " + next.getPatientName() + "?\n\n" + lines)) return;
            double total = manager.dispenseThePrescription();
            Ui.info("Dispensed", "Total cost: " + Ui.money(total));
        });
        refresh();
    }
}
