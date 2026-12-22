package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import model.Enums.AppointmentStatus;
import model.Enums.OperationsNames;
import model.Manager.Manager;
import model.PatientsFlow.Appointment;
import model.PatientsFlow.TimeSlot;
import model.People.Doctor;
import model.People.Patient;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

public class AppointmentController {

    @FXML private DatePicker datePicker;
    @FXML private HBox weekStrip;
    @FXML private Label summaryLabel;
    @FXML private VBox scheduleBox;

    private final Manager manager = Ui.manager();
    private LocalDate date = LocalDate.now();

    @FXML
    public void initialize() {
        datePicker.setValue(date);
        datePicker.valueProperty().addListener((obs, old, value) -> {
            if (value != null && !value.equals(date)) go(value);
        });
        refresh();
    }

    @FXML private void handlePrevious() { go(date.minusDays(1)); }
    @FXML private void handleToday() { go(LocalDate.now()); }
    @FXML private void handleNext() { go(date.plusDays(1)); }

    private void go(LocalDate day) {
        date = day;
        datePicker.setValue(day);
        refresh();
    }

    private void refresh() {
        fillWeek();
        Ui.run(this::fillSchedule);
    }

    private void fillWeek() {
        weekStrip.getChildren().clear();
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            Button button = new Button(day.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH))
                    + "\n" + day.getDayOfMonth());
            button.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            button.getStyleClass().add(day.equals(date) ? "week-day-btn-active" : "week-day-btn");
            button.setOnAction(e -> go(day));
            weekStrip.getChildren().add(button);
        }
    }

    private List<Doctor> activeDoctors() {
        return manager.getDoctors().stream().filter(d -> Boolean.TRUE.equals(d.getStatus())).toList();
    }

    private void fillSchedule() throws Exception {
        List<Appointment> appointments = manager.getAppointments(date);
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints half = new ColumnConstraints();
            half.setPercentWidth(50);
            grid.getColumnConstraints().add(half);
        }
        int index = 0;
        int free = 0;
        for (Doctor doctor : activeDoctors()) {
            List<TimeSlot> freeSlots = manager.getFreeTimeSlotsOfDoctor(date, doctor.getID());
            free += freeSlots.size();
            grid.add(doctorColumn(doctor, freeSlots, appointments), index % 2, index / 2);
            index++;
        }
        VBox card = new VBox(14, grid);
        card.getStyleClass().add("card");
        scheduleBox.getChildren().setAll(card);
        summaryLabel.setText(index + " Doctors • " + free + " Free Slots");
    }

    private VBox doctorColumn(Doctor doctor, List<TimeSlot> freeSlots, List<Appointment> appointments) {
        Label name = new Label("Dr. " + doctor.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2B2620;");
        Label hours = new Label(doctor.getStart().format(Ui.TIME) + " - " + doctor.getEnd().format(Ui.TIME));
        hours.getStyleClass().add("kpi-sub");
        VBox header = new VBox(2, name, hours);
        header.getStyleClass().add("doctor-header-box");

        Map<LocalTime, Appointment> booked = new HashMap<>();
        appointments.stream().filter(a -> a.getDoctor().getID() == doctor.getID())
                .forEach(a -> booked.put(a.getTimeSlot().getStart(), a));
        TreeSet<LocalTime> times = new TreeSet<>(booked.keySet());
        doctor.getTimeSlots().forEach(s -> times.add(s.getStart()));

        VBox column = new VBox(8, header);
        for (LocalTime time : times) {
            Label timeLabel = new Label(time.format(Ui.TIME));
            timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2B2620; -fx-min-width: 48;");
            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            HBox row = new HBox(10, timeLabel);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            Appointment a = booked.get(time);
            TimeSlot slot = freeSlots.stream().filter(s -> s.getStart().equals(time)).findFirst().orElse(null);
            if (a != null) {
                Label patient = new Label(a.getPatient().getName());
                patient.setStyle("-fx-font-weight: bold; -fx-text-fill: #2B2620;");
                boolean done = a.getStatus() == AppointmentStatus.COMPLETED;
                Label badge = new Label(done ? "COMPLETED" : "BOOKED • Click to Reschedule");
                badge.getStyleClass().add(done ? "badge-success" : "badge-warning");
                row.getChildren().addAll(patient, gap, badge);
                row.getStyleClass().add(done ? "slot-completed" : "slot-booked");
                if (!done && !date.isBefore(LocalDate.now())) {
                    row.setOnMouseClicked(e -> showReschedule(a));
                }
            } else {
                Label text = new Label(slot != null ? "+ Available" : "Past");
                text.getStyleClass().add("kpi-sub");
                row.getChildren().addAll(gap, text);
                row.getStyleClass().add("slot-available");
                if (slot != null) row.setOnMouseClicked(e -> book(doctor, slot));
            }
            column.getChildren().add(row);
        }
        return column;
    }

    private static <T> void display(ComboBox<T> combo, Function<T, String> text) {
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : text.apply(value);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        });
    }

    private static String slotText(TimeSlot s) {
        return s.getStart().format(Ui.TIME) + " - " + s.getEnd().format(Ui.TIME);
    }

    @FXML
    void handleBook() {
        book(null, null);
    }

    private void book(Doctor chosenDoctor, TimeSlot chosenSlot) {
        List<Patient> patients = new ArrayList<>();
        if (!Ui.run(() -> patients.addAll(manager.searchPatients("")))) return;
        patients.removeIf(p -> !p.isActive());
        if (patients.isEmpty()) {
            Ui.info("No patients", "Register a patient first, then book the appointment.");
            return;
        }

        ComboBox<Patient> patient = new ComboBox<>(FXCollections.observableArrayList(patients));
        display(patient, p -> p.getName() + " (P-" + p.getPatientID() + ")");
        ComboBox<Doctor> doctor = new ComboBox<>(FXCollections.observableArrayList(activeDoctors()));
        display(doctor, d -> "Dr. " + d.getName());
        DatePicker day = new DatePicker(date.isBefore(LocalDate.now()) ? LocalDate.now() : date);
        day.setEditable(false);
        ComboBox<TimeSlot> time = new ComboBox<>();
        display(time, AppointmentController::slotText);
        ComboBox<OperationsNames> type = new ComboBox<>(FXCollections.observableArrayList(OperationsNames.values()));
        display(type, Ui::pretty);
        type.setValue(OperationsNames.check_up);

        Runnable loadSlots = () -> {
            time.getItems().clear();
            if (doctor.getValue() != null && day.getValue() != null) {
                Ui.run(() -> time.getItems().setAll(
                        manager.getFreeTimeSlotsOfDoctor(day.getValue(), doctor.getValue().getID())));
            }
        };
        doctor.valueProperty().addListener((o, a, b) -> loadSlots.run());
        day.valueProperty().addListener((o, a, b) -> loadSlots.run());
        doctor.setValue(chosenDoctor);
        if (chosenSlot != null) {
            time.getItems().stream().filter(s -> s.getStart().equals(chosenSlot.getStart()))
                    .findFirst().ifPresent(time::setValue);
        }

        boolean booked = Ui.form("Book Appointment", "Book",
                Ui.grid("Patient:", patient, "Doctor:", doctor, "Date:", day, "Time:", time, "Type:", type),
                () -> {
                    if (patient.getValue() == null || doctor.getValue() == null || time.getValue() == null) {
                        throw new IllegalArgumentException("Choose a patient, a doctor and a time");
                    }
                    if (!manager.makeANewAppointment(time.getValue(), type.getValue(),
                            patient.getValue().getPatientID(), doctor.getValue(), day.getValue())) {
                        throw new IllegalArgumentException("That time slot is no longer free");
                    }
                });
        if (booked) go(day.getValue());
    }

    private void showReschedule(Appointment a) {
        DatePicker day = new DatePicker(a.getDate());
        day.setEditable(false);
        ComboBox<TimeSlot> time = new ComboBox<>();
        display(time, AppointmentController::slotText);
        Runnable loadSlots = () -> Ui.run(() -> {
            List<TimeSlot> slots = manager.getFreeTimeSlotsOfDoctor(day.getValue(), a.getDoctor().getID());
            if (day.getValue().equals(a.getDate())) {
                slots.add(a.getTimeSlot());
                slots.sort(Comparator.comparing(TimeSlot::getStart));
            }
            time.getItems().setAll(slots);
            time.setValue(day.getValue().equals(a.getDate()) ? a.getTimeSlot() : null);
        });
        day.valueProperty().addListener((o, x, y) -> loadSlots.run());
        loadSlots.run();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Appointment");
        dialog.setHeaderText(a.getPatient().getName() + " with Dr. " + a.getDoctor().getName()
                + " • " + Ui.pretty(a.getOperation().getName()));
        ButtonType move = new ButtonType("Reschedule", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancel Appointment", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(cancel, move, ButtonType.CLOSE);
        dialog.getDialogPane().setContent(Ui.grid("New date:", day, "New time:", time));
        dialog.getDialogPane().lookupButton(move).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            boolean ok = Ui.run(() -> {
                if (time.getValue() == null) throw new IllegalArgumentException("Choose a time");
                manager.updateAnAppointment(a.getDate(), a.getId(), day.getValue(), time.getValue());
            });
            if (!ok) event.consume();
        });
        ButtonType choice = dialog.showAndWait().orElse(ButtonType.CLOSE);
        if (choice == cancel && Ui.confirm("Cancel this appointment?")) {
            Ui.run(() -> manager.cancelAnAppointment(a.getDate(), a.getId()));
        }
        if (choice == move) go(day.getValue());
        else refresh();
    }
}
