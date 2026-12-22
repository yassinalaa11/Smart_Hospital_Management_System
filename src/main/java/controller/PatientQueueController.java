package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.Enums.Permissions;
import model.Manager.Manager;
import model.Manager.Manager.QueueView;
import model.Manager.Manager.QueuedPatient;
import model.PatientsFlow.Appointment;
import model.People.Doctor;

import java.util.ArrayList;
import java.util.List;

public class PatientQueueController {

    @FXML private Button checkInButton, callNextButton;
    @FXML private Label waitingValue, calledValue, inConsultationValue, queueTitle, queueSubtitle, countPill;
    @FXML private VBox averageWaitCard;
    @FXML private TextField doctorSearch;
    @FXML private ListView<Doctor> doctorList;
    @FXML private TableView<QueuedPatient> queueTable;
    @FXML private TableColumn<QueuedPatient, String> tokenColumn, patientColumn;

    private final Manager manager = Ui.manager();
    private List<Doctor> doctors = new ArrayList<>();

    @FXML
    public void initialize() {
        Ui.show(averageWaitCard, false);   // the system does not record waiting times
        Ui.show(checkInButton, manager.can(Permissions.Appointments));
        Ui.column(tokenColumn, QueuedPatient::token);
        Ui.column(patientColumn, q -> q.name() + "  (" + q.time().format(Ui.TIME) + ")");
        queueTable.setPlaceholder(new Label("Nobody is waiting."));
        doctorList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Doctor doctor, boolean empty) {
                super.updateItem(doctor, empty);
                setText(empty || doctor == null ? null : "Dr. " + doctor.getName());
            }
        });
        doctorList.getSelectionModel().selectedItemProperty().addListener((o, a, doctor) -> refresh());
        doctorSearch.textProperty().addListener((o, a, b) -> filter());
        Ui.run(() -> doctors = manager.getQueueDoctors());
        filter();
        doctorList.getSelectionModel().selectFirst();
        refresh();
    }

    private void filter() {
        String q = doctorSearch.getText().trim().toLowerCase();
        doctorList.setItems(FXCollections.observableArrayList(
                doctors.stream().filter(d -> d.getName().toLowerCase().contains(q)).toList()));
    }

    private Doctor selected() {
        return doctorList.getSelectionModel().getSelectedItem();
    }

    private void refresh() {
        Doctor doctor = selected();
        checkInButton.setDisable(doctor == null);
        callNextButton.setDisable(true);
        queueTable.getItems().clear();
        waitingValue.setText("0");
        calledValue.setText("0");
        inConsultationValue.setText("0");
        countPill.setText("0 Patients");
        queueTitle.setText("Selected Doctor Queue");
        queueSubtitle.setText("Select a doctor from the left list to display their waiting patients");
        if (doctor == null) return;
        Ui.run(() -> {
            QueueView view = manager.getDoctorQueue(doctor.getID());
            queueTable.setItems(FXCollections.observableArrayList(view.waiting()));
            waitingValue.setText(Integer.toString(view.waiting().size()));
            calledValue.setText(Integer.toString(view.called()));
            inConsultationValue.setText(view.currentPatient() == null ? "0" : "1");
            countPill.setText(view.waiting().size() + " Patients");
            queueTitle.setText("Dr. " + doctor.getName() + "'s Queue");
            queueSubtitle.setText(view.currentPatient() == null ? "No patient is with the doctor"
                    : "Now with the doctor: " + view.currentPatient());
            callNextButton.setDisable(view.waiting().isEmpty());
        });
    }

    @FXML
    private void handleCheckIn() {
        Doctor doctor = selected();
        if (doctor == null) return;
        List<Appointment> expected = new ArrayList<>();
        if (!Ui.run(() -> expected.addAll(manager.getPatientsToCheckIn(doctor.getID())))) return;
        if (expected.isEmpty()) {
            Ui.info("Check In", "No booked patients of Dr. " + doctor.getName() + " are left to check in today.");
            return;
        }
        ComboBox<String> patient = new ComboBox<>(FXCollections.observableArrayList(expected.stream()
                .map(a -> a.getTimeSlot().getStart().format(Ui.TIME) + "  " + a.getPatient().getName()).toList()));
        patient.getSelectionModel().selectFirst();
        Ui.form("Check In Patient", "Check In", Ui.grid("Patient:", patient), () -> {
            Appointment a = expected.get(patient.getSelectionModel().getSelectedIndex());
            if (!manager.checkInPatient(doctor.getID(), a.getId())) {
                throw new IllegalStateException("This patient could not be checked in");
            }
        });
        refresh();
    }

    @FXML
    private void handleCallNext() {
        Doctor doctor = selected();
        if (doctor == null) return;
        if (inConsultationValue.getText().equals("1")
                && !Ui.confirm("The current visit is not completed yet. Call the next patient anyway?")) {
            return;
        }
        Ui.run(() -> {
            Appointment next = manager.callAPatient(doctor.getID());
            if (next != null) Ui.info("Now calling", next.getPatient().getName() + " → Dr. " + doctor.getName());
        });
        refresh();
    }
}
