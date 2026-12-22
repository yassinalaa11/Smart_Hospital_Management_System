package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Enums.Gender;
import model.Enums.Role;
import model.Manager.Manager;
import model.People.Doctor;
import model.People.Staff;

public class AdministratorController {
    @FXML private Button doctorsButton, receptionistsButton, pharmacistsButton, accountantsButton;
    @FXML private TextField searchField;
    @FXML private TableView<Staff> staffTable;
    @FXML private TableColumn<Staff, String> idColumn, nameColumn, genderColumn, ageColumn, salaryColumn,
            usernameColumn, detailsColumn;

    private final Manager manager = Ui.manager();
    private Role role = Role.Doctor;

    @FXML
    public void initialize() {
        Ui.column(idColumn, s -> String.valueOf(s.getID()));
        Ui.column(nameColumn, Staff::getName);
        Ui.column(genderColumn, s -> s.getGender().name());
        Ui.column(ageColumn, s -> String.valueOf(s.getAge()));
        Ui.column(salaryColumn, s -> Ui.money(s.getSalary()));
        Ui.column(usernameColumn, Staff::getUserName);
        Ui.column(detailsColumn, s -> s instanceof Doctor d
                ? d.getStart().format(Ui.TIME) + " - " + d.getEnd().format(Ui.TIME) : "");
        searchField.textProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void refresh() {
        Ui.run(() -> {
            String q = searchField.getText().trim().toLowerCase();
            staffTable.setItems(FXCollections.observableArrayList(manager.getStaff(role).stream()
                    .filter(s -> s.getName().toLowerCase().contains(q) || s.getUserName().toLowerCase().contains(q)
                            || String.valueOf(s.getID()).equals(q))
                    .toList()));
            staffTable.refresh();
        });
    }

    private void view(Role chosen, Button button) {
        role = chosen;
        for (Button b : new Button[]{doctorsButton, receptionistsButton, pharmacistsButton, accountantsButton}) {
            b.setDefaultButton(b == button);
        }
        refresh();
    }

    @FXML private void handleDoctors() { view(Role.Doctor, doctorsButton); }
    @FXML private void handleReceptionists() { view(Role.Receptionist, receptionistsButton); }
    @FXML private void handlePharmacists() { view(Role.Pharmacist, pharmacistsButton); }
    @FXML private void handleAccountants() { view(Role.Accountant, accountantsButton); }
    @FXML private void handleAdd() { edit(null); }

    @FXML
    private void handleEdit() {
        Staff selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) Ui.error("Select a staff member first");
        else edit(selected);
    }

    private void edit(Staff s) {
        Doctor d = s instanceof Doctor doctor ? doctor : null;
        TextField name = new TextField(s == null ? "" : s.getName());
        ComboBox<Gender> gender = new ComboBox<>(FXCollections.observableArrayList(Gender.values()));
        gender.setValue(s == null ? null : s.getGender());
        TextField age = new TextField(s == null ? "" : String.valueOf(s.getAge()));
        TextField salary = new TextField(s == null ? "" : String.valueOf(s.getSalary()));
        TextField username = new TextField(s == null ? "" : s.getUserName());
        PasswordField password = new PasswordField();
        password.setPromptText(s == null ? "" : "Leave empty to keep");
        TextField start = new TextField(d == null ? "10:00" : d.getStart().format(Ui.TIME));
        TextField end = new TextField(d == null ? "16:00" : d.getEnd().format(Ui.TIME));

        java.util.List<Object> rows = new java.util.ArrayList<>(java.util.List.of("Name:", name, "Gender:", gender,
                "Age:", age, "Salary:", salary, "Username:", username, "Password:", password));
        if (role == Role.Doctor) rows.addAll(java.util.List.of("Shift start:", start, "Shift end:", end));

        if (Ui.form((s == null ? "Add " : "Edit ") + role, "Save", Ui.grid(rows.toArray()),
                () -> manager.saveStaff(role, s, name.getText(), gender.getValue(), age.getText(), salary.getText(),
                        username.getText(), password.getText(), start.getText(), end.getText()))) refresh();
    }
}
