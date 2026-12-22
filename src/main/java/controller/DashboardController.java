package controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.Enums.Permissions;
import model.Manager.Manager;
import model.PatientsFlow.Appointment;
import model.Reports.BillingReport;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardController {
    @FXML private Button newAppointmentButton, registerPatientButton, revenueWeek, revenueMonth, revenueYear,
            patientsWeek, patientsMonth, patientsYear;
    @FXML private Label patientsValue, appointmentsValue, invoicesValue, invoicesSub, staffValue, monthLabel;
    @FXML private Node invoicesCard, revenueCard, bedBox, patientsDelta, appointmentsDelta, invoicesDelta, staffDelta;
    @FXML private AreaChart<String, Number> revenueChart;
    @FXML private BarChart<String, Number> patientChart;
    @FXML private VBox todayBox, alertsBox;
    @FXML private GridPane calendarGrid;

    private final Manager manager = Ui.manager();
    private YearMonth month = YearMonth.now();

    @FXML
    public void initialize() {
        for (Node n : new Node[]{bedBox, patientsDelta, appointmentsDelta, invoicesDelta, staffDelta}) Ui.show(n, false);
        Ui.show(newAppointmentButton, manager.can(Permissions.Appointments));
        Ui.show(registerPatientButton, manager.can(Permissions.Patient));
        boolean money = manager.can(Permissions.Billing);
        Ui.show(invoicesCard, money);
        Ui.show(revenueCard, money);

        Ui.run(() -> {
            if (manager.can(Permissions.Patient) || manager.can(Permissions.Appointments)) {
                patientsValue.setText("" + manager.searchPatients("").stream().filter(p -> p.isActive()).count());
            } else {
                patientsValue.setText("-");
            }
            List<Appointment> today = manager.getAppointments(LocalDate.now());
            appointmentsValue.setText("" + today.size());
            todayBox.getChildren().clear();
            for (Appointment a : today) {
                todayBox.getChildren().add(new Label(a.getTimeSlot().getStart().format(Ui.TIME) + "   "
                        + a.getPatient().getName() + "  •  Dr. " + a.getDoctor().getName()
                        + "  •  " + Ui.pretty(a.getStatus())));
            }
            if (today.isEmpty()) todayBox.getChildren().add(new Label("No appointments today."));
        });
        staffValue.setText("" + (manager.getDoctors().size() + manager.getReceptionists().size()
                + manager.getPharmacists().size() + manager.getAccountants().size()
                + manager.getAdministrators().size()));
        fillAlerts();
        if (money) {
            Ui.run(() -> {
                BillingReport all = manager.getBillingReport(null, null);
                invoicesValue.setText("" + all.getTotalInvoices());
                invoicesSub.setText(Ui.money(all.getTotalRevenue()) + " collected");
            });
            showRevenue(7, revenueWeek);
        }
        showPatients(7, patientsWeek);
        fillCalendar();
    }

    private void fillAlerts() {
        alertsBox.getChildren().clear();
        if (manager.can(Permissions.Pharmacy)) {
            manager.getMedications().stream().filter(m -> m.getCount() == 0)
                    .forEach(m -> alertsBox.getChildren().add(new Label(m.getName() + " is out of stock")));
            int pending = manager.getPendingPrescriptions().size();
            if (pending > 0) alertsBox.getChildren().add(new Label(pending + " prescription(s) waiting"));
        }
        if (alertsBox.getChildren().isEmpty()) alertsBox.getChildren().add(new Label("No alerts."));
    }

    private static void select(Button chosen, Button... group) {
        for (Button b : group) {
            b.getStyleClass().removeAll("pill-toggle", "pill-toggle-active");
            b.getStyleClass().add(b == chosen ? "pill-toggle-active" : "pill-toggle");
        }
    }

    private void showRevenue(int days, Button chosen) {
        select(chosen, revenueWeek, revenueMonth, revenueYear);
        Ui.run(() -> {
            BillingReport report = manager.getBillingReport(LocalDate.now().minusDays(days - 1), LocalDate.now());
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            report.getDailyRevenue().forEach((day, value) -> series.getData().add(
                    new XYChart.Data<>(day.format(DateTimeFormatter.ofPattern("MM-dd")), value)));
            revenueChart.getData().setAll(List.of(series));
        });
    }

    /** Appointments per day (week, month) or per month (year). */
    private void showPatients(int days, Button chosen) {
        select(chosen, patientsWeek, patientsMonth, patientsYear);
        Ui.run(() -> {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
            DateTimeFormatter label = DateTimeFormatter.ofPattern(days > 31 ? "MMM" : "MM-dd", Locale.ENGLISH);
            for (LocalDate d = LocalDate.now().minusDays(days - 1); !d.isAfter(LocalDate.now()); d = d.plusDays(1)) {
                counts.merge(d.format(label), manager.getAppointments(d).size(), Integer::sum);
            }
            counts.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));
            patientChart.getData().setAll(List.of(series));
        });
    }

    private void fillCalendar() {
        monthLabel.setText(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));
        calendarGrid.getChildren().clear();
        String[] names = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        for (int i = 0; i < 7; i++) calendarGrid.add(new Label(names[i]), i, 0);
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            Label cell = new Label(String.valueOf(day));
            cell.setMinWidth(30);
            if (month.atDay(day).equals(LocalDate.now())) cell.getStyleClass().add("avatar-circle");
            calendarGrid.add(cell, (offset + day - 1) % 7, (offset + day - 1) / 7 + 1);
        }
    }

    @FXML private void handlePreviousMonth() { month = month.minusMonths(1); fillCalendar(); }
    @FXML private void handleNextMonth() { month = month.plusMonths(1); fillCalendar(); }
    @FXML private void handleRevenueWeek() { showRevenue(7, revenueWeek); }
    @FXML private void handleRevenueMonth() { showRevenue(30, revenueMonth); }
    @FXML private void handleRevenueYear() { showRevenue(365, revenueYear); }
    @FXML private void handlePatientsWeek() { showPatients(7, patientsWeek); }
    @FXML private void handlePatientsMonth() { showPatients(30, patientsMonth); }
    @FXML private void handlePatientsYear() { showPatients(365, patientsYear); }
    @FXML private void handleNewAppointment() { HomeController.goToAppointments(); }
    @FXML private void handleRegisterPatient() { HomeController.goToPatients(); }
}
