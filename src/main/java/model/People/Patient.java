package model.People;
import java.util.Collections;
import model.Exceptions.ValidationException;
import model.Core.Medication;
import model.Core.Operation;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class Patient {
    private static int nextID = 1;
    private final int patientID;
    private String name;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private boolean active;
    private ArrayList<PatientHistory> history = new ArrayList<>();
    private ArrayList<Operation> operations;
    private transient ArrayList<String> Errors = new ArrayList<>();
    private String allergies = "";
    private Patient() { patientID = 0; }

    public static void syncIds(int highest) { nextID = Math.max(nextID, highest + 1); }

    public String getAllergies() { return allergies; }
    public void setAllergies(String value) { allergies = value == null ? "" : value.trim(); }

    public Patient(String name, String phone, String address,
                   LocalDate dateOfBirth) {

        validate(name, phone, address, dateOfBirth);
        if (!Errors.isEmpty())
            throw new ValidationException(Errors);
        this.patientID =  nextID++;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.active = true;
        operations = new ArrayList<>();
    }

    private void validate(String name, String phone, String address,
                          LocalDate dateOfBirth) {

        if (name == null || name.trim().isEmpty())
            Errors.add("Name");

        if (phone == null || !phone.matches("\\d{7,15}"))
            Errors.add("phone");

        if (address == null || address.trim().isEmpty())
            Errors.add("Address");

        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now()))
            Errors.add("DateOFBirth");

    }

    // Getters
    public int getPatientID() {
        return patientID;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public boolean isActive() {
        return active;
    }

    public void addOperation(Operation o){
        if(o != null)operations.add(o);
    }


    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Invalid patient name");

        this.name = name;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\d{7,15}"))
            throw new IllegalArgumentException("Invalid phone number");

        this.phone = phone;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty())
            throw new IllegalArgumentException("Invalid address");

        this.address = address;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Invalid date of birth");

        this.dateOfBirth = dateOfBirth;
    }

    public void addHistory(PatientHistory h) {
        history.add(h);
    }
    /** Newest visit first. */
    public ArrayList<PatientHistory> getHistory(){
        ArrayList<PatientHistory> copy = new ArrayList<>(history);
        Collections.reverse(copy);
        return copy;
    }

    public void activate() {
        active = true;
    }

    public void deactivate() {
        active = false;
    }

    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

}