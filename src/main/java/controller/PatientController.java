package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import model.Manager.Manager;
import model.People.Patient;
import model.People.PatientHistory;

import java.util.List;

public class PatientController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, String> idColumn, nameColumn, phoneColumn, ageColumn, visitColumn, statusColumn;
    @FXML private TableColumn<Patient, Patient> actionsColumn;

    private final Manager manager = Ui.manager();

    @FXML
    public void initialize() {
        statusCombo.getItems().setAll("All Statuses", "Active", "Inactive");
        statusCombo.setValue("All Statuses");
        Ui.column(idColumn, p -> "P-" + p.getPatientID());
        Ui.column(nameColumn, p -> p.getName() + (p.getAllergies().isEmpty() ? "" : "\nAllergies: " + p.getAllergies()));
        Ui.column(phoneColumn, Patient::getPhone);
        Ui.column(ageColumn, p -> String.valueOf(p.getAge()));
        Ui.column(visitColumn, p -> p.getHistory().isEmpty() ? "-" : p.getHistory().get(0).getDate().format(Ui.DATE));
        Ui.column(statusColumn, p -> p.isActive() ? "Active" : "Inactive");
        actionsColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue()));
        actionsColumn.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Patient p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    return;
                }
                Button view = new Button("View");
                Button edit = new Button("Edit");
                Button toggle = new Button(p.isActive() ? "Deactivate" : "Activate");
                view.setOnAction(e -> showRecord(p));
                edit.setOnAction(e -> edit(p));
                toggle.setOnAction(e -> {
                    Ui.run(() -> manager.setPatientActive(p.getPatientID(), !p.isActive()));
                    refresh();
                });
                setGraphic(new HBox(4, view, edit, toggle));
            }
        });
        patientTable.setPlaceholder(new Label("No patients found."));
        searchField.textProperty().addListener((o, a, b) -> refresh());
        statusCombo.valueProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void refresh() {
        Ui.run(() -> {
            String status = statusCombo.getValue();
            List<Patient> found = manager.searchPatients(searchField.getText()).stream()
                    .filter(p -> "All Statuses".equals(status) || p.isActive() == "Active".equals(status))
                    .toList();
            patientTable.setItems(FXCollections.observableArrayList(found));
        });
    }

    @FXML private void handleRegister() { edit(null); }

    private void edit(Patient p) {
        TextField name = new TextField(p == null ? "" : p.getName());
        TextField phone = new TextField(p == null ? "" : p.getPhone());
        TextField address = new TextField(p == null ? "" : p.getAddress());
        DatePicker birth = new DatePicker(p == null ? null : p.getDateOfBirth());
        TextField allergies = new TextField(p == null ? "" : p.getAllergies());
        boolean saved = Ui.form(p == null ? "Register Patient" : "Edit Patient", "Save",
                Ui.grid("Name:", name, "Phone:", phone, "Address:", address, "Date of birth:", birth,
                        "Allergies:", allergies),
                () -> {
                    if (name.getText().isBlank() || address.getText().isBlank())
                        throw new IllegalArgumentException("Name and address are required");
                    if (!phone.getText().matches("\\d{7,15}"))
                        throw new IllegalArgumentException("Phone must be 7 to 15 digits");
                    if (birth.getValue() == null || birth.getValue().isAfter(java.time.LocalDate.now()))
                        throw new IllegalArgumentException("Choose a valid date of birth");
                    if (p == null) {
                        manager.constructNewPatient(name.getText(), phone.getText(), address.getText(),
                                birth.getValue(), allergies.getText());
                    } else {
                        manager.updatePatient(p.getPatientID(), name.getText(), phone.getText(), address.getText(),
                                birth.getValue(), allergies.getText());
                    }
                });
        if (saved) refresh();
    }

    private void showRecord(Patient p) {
        StringBuilder text = new StringBuilder("Address: " + p.getAddress() + "\nAllergies: "
                + (p.getAllergies().isEmpty() ? "None recorded" : p.getAllergies()) + "\n\n");
        for (PatientHistory h : p.getHistory()) text.append(h.getHistory()).append("\n\n----------\n\n");
        if (p.getHistory().isEmpty()) text.append("No visits yet.");
        TextArea area = new TextArea(text.toString());
        area.setEditable(false);
        area.setWrapText(true);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Medical Record");
        alert.setHeaderText(p.getName() + " (P-" + p.getPatientID() + ")");
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }
}
