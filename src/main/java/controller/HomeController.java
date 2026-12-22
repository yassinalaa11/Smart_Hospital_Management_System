package controller;

import app.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import model.Enums.Permissions;
import model.Manager.Manager;
import model.People.Staff;

import java.util.Map;

public class HomeController {
    @FXML private Button navHome, navPatients, navAppointments, navQueue, navConsultations,
            navPharmacy, navBilling, navReports, navAdmin;
    @FXML private Label pageTitle, roleLabel, roleBadge, nameLabel, avatarLabel, topAvatarLabel;
    @FXML private StackPane contentPane;

    private record Page(String fxml, String title, Permissions permission) {}

    private Map<Button, Page> pages;
    private static HomeController instance;

    @FXML
    public void initialize() {
        instance = this;
        pages = Map.of(
                navHome, new Page("Dashboard", "Dashboard", Permissions.Home),
                navPatients, new Page("Patient", "Patients", Permissions.Patient),
                navAppointments, new Page("Appointment", "Appointments", Permissions.Appointments),
                navQueue, new Page("PatientQueue", "Queue", Permissions.PatientQueue),
                navConsultations, new Page("Consultation", "Consultations", Permissions.Consultations),
                navPharmacy, new Page("Pharmacy", "Pharmacy", Permissions.Pharmacy),
                navBilling, new Page("billing", "Billing", Permissions.Billing),
                navReports, new Page("reports", "Reports", Permissions.Reports),
                navAdmin, new Page("Administrator", "Admin", Permissions.Admin));

        Manager manager = Ui.manager();
        pages.forEach((button, page) -> {
            Ui.show(button, manager.can(page.permission()));
            button.setOnAction(e -> open(button));
        });

        Staff user = manager.getUser();
        String role = user.getClass().getSimpleName();
        String initials = user.getName().substring(0, Math.min(2, user.getName().length())).toUpperCase();
        roleLabel.setText(role);
        roleBadge.setText(role);
        nameLabel.setText(user.getName());
        avatarLabel.setText(initials);
        topAvatarLabel.setText(initials);
        open(navHome);
    }

    private void open(Button button) {
        Page page = pages.get(button);
        Ui.run(() -> contentPane.getChildren().setAll(
                (javafx.scene.Node) FXMLLoader.load(getClass().getResource("/view/" + page.fxml() + ".fxml"))));
        pageTitle.setText(page.title());
        pages.keySet().forEach(b -> {
            b.getStyleClass().removeAll("nav-button", "nav-button-active");
            b.getStyleClass().add(b == button ? "nav-button-active" : "nav-button");
        });
    }

    /** Used by the dashboard shortcuts. */
    static void goToAppointments() { instance.open(instance.navAppointments); }
    static void goToPatients() { instance.open(instance.navPatients); }

    @FXML
    private void handleSignOut() {
        Ui.manager().logout();
        Ui.run(() -> MainApp.showScreen("/view/login.fxml", 960, 620));
    }
}
