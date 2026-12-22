package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.Core.Medication;
import model.Core.Prescription;
import model.Manager.Manager;
import model.Manager.Manager.ConsultationEntry;
import model.People.Patient;
import model.People.PatientHistory;

import java.util.ArrayList;
import java.util.List;

public class ConsultationController {

    @FXML private Label lblHeaderPatient, lblHeaderMeta, lblAllergies;
    @FXML private ComboBox<ConsultationEntry> patientSelectCombo;
    @FXML private Button btnVitalsView, btnHistory, btnPrescription, btnCompleteVisit;
    @FXML private ListView<PatientHistory> historyListView, fullHistoryListView;
    @FXML private ListView<Prescription.Item> summaryMedicationsListView, prescriptionListView;
    @FXML private VBox vitalsPane, historyPane, prescriptionPane, medicationCheckBoxList;
    @FXML private TextField bpField, hrField, tempField, o2Field, diagnosisField, historySearchField, dosageField;
    @FXML private TextArea notesArea, historyDetailsArea;
    @FXML private Spinner<Integer> quantitySpinner;

    private final Manager manager = Ui.manager();
    private final ObservableList<Prescription.Item> prescription = FXCollections.observableArrayList();
    private final ObservableList<PatientHistory> history = FXCollections.observableArrayList();
    private ConsultationEntry current;
    private boolean loading;

    @FXML
    public void initialize() {
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 1));
        quantitySpinner.setEditable(true);
        prescriptionListView.setItems(prescription);
        summaryMedicationsListView.setItems(prescription);
        prescriptionListView.setPlaceholder(new Label("Nothing added yet."));
        summaryMedicationsListView.setPlaceholder(new Label("Nothing added yet."));

        FilteredList<PatientHistory> filtered = new FilteredList<>(history);
        historySearchField.textProperty().addListener((o, a, text) -> filtered.setPredicate(
                h -> h.getHistory().toLowerCase().contains(text.trim().toLowerCase())));
        historyListView.setItems(history);
        fullHistoryListView.setItems(filtered);
        for (ListView<PatientHistory> list : List.of(historyListView, fullHistoryListView)) {
            list.setPlaceholder(new Label("No previous visits."));
            list.setCellFactory(l -> new ListCell<>() {
                @Override
                protected void updateItem(PatientHistory h, boolean empty) {
                    super.updateItem(h, empty);
                    setText(empty || h == null ? null
                            : h.getDate().format(Ui.DATE) + " • " + h.getDiagnosis() + " • Dr. " + h.getDoctorName());
                }
            });
        }
        fullHistoryListView.getSelectionModel().selectedItemProperty().addListener(
                (o, a, h) -> historyDetailsArea.setText(h == null ? "" : h.getHistory()));
        historyListView.setOnMouseClicked(e -> {
            PatientHistory h = historyListView.getSelectionModel().getSelectedItem();
            if (h == null) return;
            handleShowHistory();
            historySearchField.clear();
            fullHistoryListView.getSelectionModel().select(h);
        });

        loadMedications();
        patientSelectCombo.valueProperty().addListener((o, old, entry) -> {
            if (!loading && entry != null) select(entry);
        });
        loadPatients();
        handleShowVitals();
    }

    private void loadMedications() {
        medicationCheckBoxList.getChildren().clear();
        Ui.run(() -> {
            for (Medication m : manager.getMedications()) {
                CheckBox box = new CheckBox(m.getName() + (m.getCount() == 0 ? "  (out of stock)" : ""));
                box.setUserData(m.getName());
                box.getStyleClass().add("med-checkbox");
                medicationCheckBoxList.getChildren().add(box);
            }
        });
    }

    private void loadPatients() {
        loading = true;
        Ui.run(() -> {
            List<ConsultationEntry> entries = manager.getConsultationPatients();
            patientSelectCombo.setItems(FXCollections.observableArrayList(entries));
            ConsultationEntry inRoom = entries.stream()
                    .filter(e -> e.state().equals("In consultation")).findFirst().orElse(null);
            patientSelectCombo.setValue(inRoom);
            showPatient(inRoom);
        });
        loading = false;
    }

    private void select(ConsultationEntry entry) {
        if (!entry.state().equals("In consultation")
                && !Ui.run(() -> manager.startConsultation(entry.doctorId(), entry.patientId()))) {
            return;
        }
        showPatient(new ConsultationEntry(entry.doctorId(), entry.doctorName(),
                entry.patientId(), entry.patientName(), "In consultation"));
    }

    private void showPatient(ConsultationEntry entry) {
        current = entry;
        clearForm();
        history.clear();
        btnCompleteVisit.setDisable(entry == null);
        if (entry == null) {
            lblHeaderPatient.setText("No patient selected");
            lblHeaderMeta.setText(patientSelectCombo.getItems().isEmpty()
                    ? "No patients are booked or waiting today" : "Choose a patient from the list");
            lblAllergies.setText("-");
            return;
        }
        Ui.run(() -> {
            Patient p = manager.getPatient(entry.patientId());
            lblHeaderPatient.setText("Patient: " + p.getName());
            lblHeaderMeta.setText("Patient ID P-" + p.getPatientID() + " • " + p.getAge() + " years • Dr. "
                    + entry.doctorName());
            lblAllergies.setText(p.getAllergies().isEmpty() ? "None recorded" : p.getAllergies());
            history.setAll(manager.getPatientHistory(entry.patientId()));
        });
    }

    private void clearForm() {
        for (TextField field : new TextField[]{bpField, hrField, tempField, o2Field, diagnosisField, dosageField}) {
            field.clear();
        }
        notesArea.clear();
        historyDetailsArea.clear();
        prescription.clear();
        quantitySpinner.getValueFactory().setValue(1);
        for (Node node : medicationCheckBoxList.getChildren()) {
            if (node instanceof CheckBox box) box.setSelected(false);
        }
    }

    private List<CheckBox> ticked() {
        List<CheckBox> result = new ArrayList<>();
        for (Node node : medicationCheckBoxList.getChildren()) {
            if (node instanceof CheckBox box && box.isSelected()) result.add(box);
        }
        return result;
    }

    @FXML
    private void handleAddMedication() {
        Ui.run(() -> {
            if (ticked().isEmpty()) throw new IllegalArgumentException("Tick at least one medication");
            int quantity;
            try {
                quantity = Integer.parseInt(quantitySpinner.getEditor().getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Quantity must be a whole number");
            }
            for (CheckBox box : ticked()) {
                prescription.add(new Prescription.Item((String) box.getUserData(), quantity, dosageField.getText()));
                box.setSelected(false);
            }
            dosageField.clear();
        });
    }

    @FXML
    private void handleRemoveMedication() {
        Prescription.Item item = prescriptionListView.getSelectionModel().getSelectedItem();
        if (item != null) prescription.remove(item);
    }

    @FXML
    private void handleCompleteVisit() {
        if (current == null) return;
        if (!ticked().isEmpty()) {
            Ui.error("Some medications are ticked but not added. Press \"+ Add\" or untick them.");
            handleShowPrescription();
            return;
        }
        boolean done = Ui.run(() -> {
            if (!manager.completePatientVisit(current.doctorId(), bpField.getText(), hrField.getText(),
                    tempField.getText(), o2Field.getText(), diagnosisField.getText(), notesArea.getText(),
                    new ArrayList<>(prescription))) {
                throw new IllegalStateException("There is no current patient");
            }
        });
        if (!done) return;
        Ui.info("Visit completed", "The visit of " + current.patientName()
                + " was saved and an invoice was created automatically"
                + (prescription.isEmpty() ? "." : "; the prescription was sent to the pharmacy."));
        loadPatients();
        handleShowVitals();
    }

    @FXML private void handleShowVitals() { showPanel(vitalsPane, btnVitalsView); }
    @FXML private void handleShowHistory() { showPanel(historyPane, btnHistory); }
    @FXML private void handleShowPrescription() { showPanel(prescriptionPane, btnPrescription); }

    private void showPanel(VBox panel, Button tab) {
        for (VBox p : new VBox[]{vitalsPane, historyPane, prescriptionPane}) Ui.show(p, p == panel);
        for (Button b : new Button[]{btnVitalsView, btnHistory, btnPrescription}) {
            b.getStyleClass().removeAll("btn-tab-active", "btn-secondary");
            b.getStyleClass().add(b == tab ? "btn-tab-active" : "btn-secondary");
        }
    }
}
