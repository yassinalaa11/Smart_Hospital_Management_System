package model.Manager;

import model.Billing.*;
import model.Connections.*;
import model.Core.*;
import model.Enums.*;
import model.Login.Account;
import model.Login.Login;
import model.PatientsFlow.*;
import model.People.*;
import model.Reports.BillingReport;
import model.Reports.ReportService;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class Manager {
    public record QueuedPatient(String token, String name, LocalTime time) {}
    public record QueueView(List<QueuedPatient> waiting, int called, String currentPatient) {}
    public record ConsultationEntry(int doctorId, String doctorName, int patientId, String patientName, String state) {
        @Override
        public String toString() { return patientName + " - " + state; }
    }

    private final ArrayList<Accountant> accountants;
    private final ArrayList<Administrator> administrators;
    private final ArrayList<Doctor> doctors;
    private final ArrayList<Receptionist> receptionists;
    private final ArrayList<Pharmacist> pharmacists;
    private final Pharmacy pharmacy;
    private final AppointmentManager appointments = new AppointmentManager();
    private final BillingService billingService;
    private final ReportService reportService;
    private Staff user;

    private static Manager manager;

    private Manager() throws IOException {
        accountants = new ConnectAccountant().loadAll();
        administrators = new ConnectAdministrator().loadAll();
        doctors = new ConnectDoctor().loadAll();
        receptionists = new ConnectReceptionist().loadAll();
        pharmacists = new ConnectPharmacist().loadAll();
        doctors.sort(Comparator.comparingInt(Doctor::getID));
        accountants.forEach(s -> Accountant.syncIds(s.getID()));
        administrators.forEach(s -> Administrator.syncIds(s.getID()));
        doctors.forEach(s -> Doctor.syncIds(s.getID()));
        receptionists.forEach(s -> Receptionist.syncIds(s.getID()));
        pharmacists.forEach(s -> Pharmacist.syncIds(s.getID()));
        new ConnectPatient().loadAll().forEach(p -> Patient.syncIds(p.getPatientID()));
        pharmacy = new ConnectPharmacy().read();
        billingService = new BillingService();
        reportService = new ReportService(billingService);
    }

    public static Manager buildManger() throws IOException {
        if (manager == null) manager = new Manager();
        return manager;
    }

    public ArrayList<Doctor> getDoctors() { return doctors; }
    public ArrayList<Accountant> getAccountants() { return accountants; }
    public ArrayList<Administrator> getAdministrators() { return administrators; }
    public ArrayList<Receptionist> getReceptionists() { return receptionists; }
    public ArrayList<Pharmacist> getPharmacists() { return pharmacists; }
    public Staff getUser() { return user; }

    //--------------------------------------Login module--------------------------------------------------------

    public void login(String username, String password, Role role) throws IOException {
        user = new Login().login(username, password, role);
    }

    public void logout() { user = null; }

    public boolean can(Permissions p) { return user != null && user.hasPermission(p); }

    private void require(Permissions... any) {
        for (Permissions p : any) if (can(p)) return;
        throw new SecurityException("You do not have permission to do this");
    }

    //-----------------------------------------Patients-----------------------------------------------------

    private Patient loadPatient(int id) throws IOException {
        Patient p = new ConnectPatient(Integer.toString(id)).read();
        if (p == null) throw new IllegalArgumentException("Patient not found: " + id);
        return p;
    }

    private void savePatient(Patient p) throws IOException {
        new ConnectPatient(Integer.toString(p.getPatientID())).write(p);
    }

    public Patient getPatient(int id) throws IOException {
        require(Permissions.Patient, Permissions.Consultations);
        return loadPatient(id);
    }

    public List<Patient> searchPatients(String query) throws IOException {
        require(Permissions.Patient, Permissions.Appointments, Permissions.Billing);
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Patient> found = new ArrayList<>(new ConnectPatient().loadAll());
        found.removeIf(p -> !(p.getName().toLowerCase().contains(q) || p.getPhone().contains(q)
                || Integer.toString(p.getPatientID()).equals(q.replace("p-", ""))));
        found.sort(Comparator.comparingInt(Patient::getPatientID));
        return found;
    }

    public void constructNewPatient(String name, String phone, String address, LocalDate dateOfBirth,
                                    String allergies) throws IOException {
        require(Permissions.Patient);
        Patient p = new Patient(name, phone, address, dateOfBirth);
        p.setAllergies(allergies);
        savePatient(p);
    }

    public void updatePatient(int id, String name, String phone, String address, LocalDate dateOfBirth,
                              String allergies) throws IOException {
        require(Permissions.Patient);
        Patient p = loadPatient(id);
        p.setName(name);
        p.setPhone(phone);
        p.setAddress(address);
        p.setDateOfBirth(dateOfBirth);
        p.setAllergies(allergies);
        savePatient(p);
    }

    public void setPatientActive(int id, boolean active) throws IOException {
        require(Permissions.Patient);
        Patient p = loadPatient(id);
        if (active) p.activate(); else p.deactivate();
        savePatient(p);
    }

    public List<PatientHistory> getPatientHistory(int id) throws IOException {
        require(Permissions.Patient, Permissions.Consultations);
        return loadPatient(id).getHistory();
    }

    //-----------------------------------------Appointments--------------------------------------------------

    private Doctor doctor(int id) {
        return doctors.stream().filter(d -> d.getID() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + id));
    }

    private List<Appointment> appointmentsOn(LocalDate date) throws IOException {
        List<Appointment> list = new ArrayList<>(appointments.getDayAppointments(date).values());
        for (Appointment a : list) a.attach(doctor(a.getDoctorId()), loadPatient(a.getPatientId()));
        list.sort(Comparator.comparing(a -> a.getTimeSlot().getStart()));
        return list;
    }

    public List<Appointment> getAppointments(LocalDate date) throws IOException {
        require(Permissions.Home);
        return appointmentsOn(date);
    }

    public ArrayList<TimeSlot> getFreeTimeSlotsOfDoctor(LocalDate date, int id) throws IOException {
        require(Permissions.Appointments);
        return appointments.getFreeDoctorSlot(date, doctor(id));
    }

    public boolean makeANewAppointment(TimeSlot ts, OperationsNames opName, int patientID, Doctor d,
                                       LocalDate date) throws IOException {
        require(Permissions.Appointments);
        return appointments.makeAppointment(ts, new Operation(opName), loadPatient(patientID), d, date);
    }

    public void updateAnAppointment(LocalDate date, int appointmentId, LocalDate newDate, TimeSlot newTs) throws IOException {
        require(Permissions.Appointments);
        Appointment a = appointments.searchApp(date, appointmentId);
        if (a == null) throw new IllegalArgumentException("Appointment doesn't exist!");
        appointments.updateAppointment(date, appointmentId, newDate, newTs, doctor(a.getDoctorId()));
    }

    public void cancelAnAppointment(LocalDate date, int appointmentId) throws IOException {
        require(Permissions.Appointments);
        appointments.closeAppointment(date, appointmentId);
    }

    //-----------------------------------------Queue---------------------------------------------------------

    private void saveDoctor(Doctor d) throws IOException {
        new ConnectDoctor(Integer.toString(d.getID())).write(d);
    }

    /** A doctor sees only their own queue; other roles see every active doctor. */
    public List<Doctor> getQueueDoctors() {
        require(Permissions.PatientQueue);
        return doctors.stream().filter(d -> Boolean.TRUE.equals(d.getStatus()))
                .filter(d -> !(user instanceof Doctor) || d.getID() == user.getID()).toList();
    }

    public QueueView getDoctorQueue(int doctorId) throws IOException {
        require(Permissions.PatientQueue);
        Doctor d = doctor(doctorId);
        List<QueuedPatient> waiting = new ArrayList<>();
        for (DoctorQueue.Entry e : d.getPatients().waiting()) {
            waiting.add(new QueuedPatient("T-" + e.getAppointmentId(), loadPatient(e.getPatientId()).getName(), e.getTime()));
        }
        String current = d.getCurrentPatientId() == null ? null : loadPatient(d.getCurrentPatientId()).getName();
        return new QueueView(waiting, d.getPatients().called(), current);
    }

    public List<Appointment> getPatientsToCheckIn(int doctorId) throws IOException {
        require(Permissions.Appointments);
        DoctorQueue queue = doctor(doctorId).getPatients();
        return appointmentsOn(LocalDate.now()).stream()
                .filter(a -> a.getDoctorId() == doctorId && a.getStatus() == AppointmentStatus.SCHEDULED
                        && !queue.hasCheckedIn(a.getId()))
                .toList();
    }

    public boolean checkInPatient(int doctorId, int appointmentId) throws IOException {
        require(Permissions.Appointments);
        Appointment a = appointments.searchApp(LocalDate.now(), appointmentId);
        Doctor d = doctor(doctorId);
        if (a == null || a.getDoctorId() != doctorId || !d.getPatients().push(a)) return false;
        saveDoctor(d);
        return true;
    }

    public Appointment callAPatient(int doctorId) throws IOException {
        require(Permissions.PatientQueue);
        Doctor d = doctor(doctorId);
        DoctorQueue.Entry e = d.getPatients().pop();
        if (e == null) return null;
        d.setCurrentPatientId(e.getPatientId());
        saveDoctor(d);
        Appointment a = appointments.searchApp(LocalDate.now(), e.getAppointmentId());
        if (a != null) a.attach(d, loadPatient(e.getPatientId()));
        return a;
    }

    //-----------------------------------------Consultation--------------------------------------------------

    public List<ConsultationEntry> getConsultationPatients() throws IOException {
        require(Permissions.Consultations);
        List<ConsultationEntry> list = new ArrayList<>();
        List<Appointment> today = appointmentsOn(LocalDate.now());
        for (Doctor d : doctors) {
            if (user instanceof Doctor && d.getID() != user.getID()) continue;
            Set<Integer> added = new HashSet<>();
            Integer current = d.getCurrentPatientId();
            if (current != null) add(list, added, d, current, "In consultation");
            for (DoctorQueue.Entry e : d.getPatients().waiting()) add(list, added, d, e.getPatientId(), "Waiting");
            for (Appointment a : today) {
                if (a.getDoctorId() == d.getID() && a.getStatus() == AppointmentStatus.SCHEDULED) {
                    add(list, added, d, a.getPatientId(), "Booked");
                }
            }
        }
        return list;
    }

    private void add(List<ConsultationEntry> list, Set<Integer> added, Doctor d, int patientId, String state) throws IOException {
        if (added.add(patientId)) {
            list.add(new ConsultationEntry(d.getID(), d.getName(), patientId, loadPatient(patientId).getName(), state));
        }
    }

    public void startConsultation(int doctorId, int patientId) throws IOException {
        require(Permissions.Consultations);
        Doctor d = doctor(doctorId);
        d.setCurrentPatientId(patientId);
        saveDoctor(d);
    }

    public boolean completePatientVisit(int doctorId, String bp, String hr, String temp, String o2, String diagnosis,
                                        String notes, List<Prescription.Item> items) throws IOException {
        require(Permissions.Consultations);
        Doctor d = doctor(doctorId);
        if (d.getCurrentPatientId() == null) return false;
        if (diagnosis == null || diagnosis.isBlank()) throw new IllegalArgumentException("Enter a diagnosis");
        Patient p = loadPatient(d.getCurrentPatientId());
        PatientHistory h = new PatientHistory(LocalDate.now(), d.getName(), d.getID(), diagnosis.trim(), notes,
                String.join(", ", items.stream().map(Object::toString).toList()));
        h.setVitals(bp, hr, temp, o2);
        p.addHistory(h);
        savePatient(p);
        if (!items.isEmpty()) {
            pharmacy.addPrescription(new Prescription(p.getName(), items));
            savePharmacy();
        }
        Appointment visit = appointmentsOn(LocalDate.now()).stream()
                .filter(a -> a.getDoctorId() == doctorId && a.getPatientId() == p.getPatientID()
                        && a.getStatus() == AppointmentStatus.SCHEDULED)
                .findFirst().orElseThrow(() -> new IllegalStateException("No scheduled appointment found for this visit"));
        billingService.createVisitInvoice("P-" + p.getPatientID(), p.getName(), visit.getId(),
                visit.getOperation().getName().name(), visit.getOperation().cost(1));
        appointments.completeAppointment(LocalDate.now(), doctorId, p.getPatientID());
        d.setCurrentPatientId(null);
        saveDoctor(d);
        return true;
    }

    //--------------------------------------Pharmacy----------------------------------------------------------

    private void savePharmacy() throws IOException { new ConnectPharmacy().write(pharmacy); }

    public List<Medication> getMedications() {
        require(Permissions.Pharmacy, Permissions.Consultations);
        return pharmacy.getMedications();
    }

    public List<Prescription> getPendingPrescriptions() {
        require(Permissions.Pharmacy);
        return pharmacy.getPending();
    }

    public void addMedication(String name, String price, String stock) throws IOException {
        require(Permissions.Pharmacy);
        pharmacy.addMedication(name, parseMoney(price, "Price"), parseWhole(stock, "Stock"));
        savePharmacy();
    }

    public void restockMedication(String name, String quantity) throws IOException {
        require(Permissions.Pharmacy);
        pharmacy.restock(name, parseWhole(quantity, "Quantity"));
        savePharmacy();
    }

    public double dispenseThePrescription() throws IOException {
        require(Permissions.Pharmacy);
        double total = pharmacy.dispenseNext();
        savePharmacy();
        return total;
    }

    private int parseWhole(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }

    //-------------------------------------Billing------------------------------------------------------------

    public enum DiscountType { NONE, PERCENTAGE, FIXED }

    private Staff requireAccountant() {
        require(Permissions.Billing);
        return user;
    }

    private double parseMoney(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value)) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number");
        }
    }

    private DiscountStrategy buildDiscount(DiscountType type, String valueText) {
        if (type == null || type == DiscountType.NONE) {
            return new NoDiscountStrategy();
        }
        double value = parseMoney(valueText, "Discount");
        if (type == DiscountType.PERCENTAGE) {
            return new PercentageDiscountStrategy(value);
        }
        return new FixedAmountDiscountStrategy(value);
    }

    public ArrayList<Invoice> searchInvoices(String query) {
        requireAccountant();
        String q = (query == null) ? "" : query.trim().toLowerCase();
        ArrayList<Invoice> result = new ArrayList<>();
        for (Invoice invoice : billingService.getAllInvoices()) {
            if (q.isEmpty()
                    || invoice.getInvoiceId().toLowerCase().contains(q)
                    || invoice.getPatientName().toLowerCase().contains(q)
                    || invoice.getPatientId().toLowerCase().contains(q)) {
                result.add(invoice);
            }
        }
        Collections.reverse(result);   // newest first
        return result;
    }

    public Invoice getInvoice(String invoiceId) {
        requireAccountant();
        Invoice invoice = billingService.findById(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice not found: " + invoiceId);
        }
        return invoice;
    }

    public InvoiceItem makeInvoiceItem(String description, String quantityText, String unitPriceText) {
        int quantity;
        try {
            quantity = Integer.parseInt(quantityText.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Quantity must be a whole number");
        }
        return new InvoiceItem(description, quantity, parseMoney(unitPriceText, "Unit price"));
    }

    public Invoice createInvoice(String patientId, String patientName, List<InvoiceItem> items,
                                 DiscountType discountType, String discountValueText) throws IOException {
        Staff accountant = requireAccountant();
        DiscountStrategy discount = buildDiscount(discountType, discountValueText);
        return billingService.createInvoice(accountant, patientId, patientName, items, discount);
    }


    public Payment processPayment(String invoiceId, String amountText, PaymentType method) throws IOException {
        Staff accountant = requireAccountant();
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Select an invoice first");
        }
        if (method == null) {
            throw new IllegalArgumentException("Choose a payment method");
        }
        double amount = parseMoney(amountText, "Amount");
        return billingService.recordPayment(accountant, invoiceId, amount, method);
    }

    public Invoice applyDiscountToInvoice(String invoiceId, DiscountType type, String valueText) throws IOException {
        Staff accountant = requireAccountant();
        return billingService.applyDiscount(accountant, invoiceId, buildDiscount(type, valueText));
    }

    public double getTotalRevenue() {
        requireAccountant();
        return billingService.getTotalRevenue();
    }

    public double getTotalUnpaidBalance() {
        requireAccountant();
        return billingService.getTotalUnpaidBalance();
    }

    //-------------------------------------Reports--------------------------------------------------------

    public BillingReport getBillingReport(LocalDate from, LocalDate to) {
        require(Permissions.Reports);
        return reportService.generateBillingReport(user, from, to);
    }

    public List<Invoice> searchReportInvoices(String query, InvoiceStatus status, LocalDate from, LocalDate to,
                                              boolean newestFirst) {
        require(Permissions.Reports);
        return reportService.searchInvoices(user, query, status, from, to, newestFirst);
    }

    //-------------------------------------Administration-------------------------------------------------

    public List<Staff> getStaff(Role role) {
        require(Permissions.Admin);
        return new ArrayList<>(switch (role) {
            case Doctor -> doctors;
            case Receptionist -> receptionists;
            case Pharmacist -> pharmacists;
            case Accountant -> accountants;
            case Administrator -> administrators;
        });
    }

    /** Adds a staff member when existing is null, otherwise edits it. A blank password keeps the old one. */
    public void saveStaff(Role role, Staff existing, String name, Gender gender, String ageText, String salaryText,
                          String username, String password, String startText, String endText) throws IOException {
        require(Permissions.Admin);
        int age = parseWhole(ageText, "Age");
        double salary = parseMoney(salaryText, "Salary");
        if (name == null || name.isBlank() || username == null || username.isBlank() || gender == null)
            throw new IllegalArgumentException("Name, gender and username are required");
        if (age <= 0 || salary <= 0) throw new IllegalArgumentException("Age and salary must be positive");
        if (existing == null && (password == null || password.isBlank()))
            throw new IllegalArgumentException("Password is required");
        String login = username.trim();
        Map<String, Account> accounts = new ConnectUsers().read();
        if (accounts.containsKey(login) && (existing == null || !login.equals(existing.getUserName())))
            throw new IllegalArgumentException("This username is already used");
        LocalTime start = null, end = null;
        if (role == Role.Doctor) {
            try {
                start = LocalTime.parse(startText.trim());
                end = LocalTime.parse(endText.trim());
            } catch (java.time.format.DateTimeParseException e) {
                throw new IllegalArgumentException("Write the shift like 09:00");
            }
            if (end.getHour() <= start.getHour()) throw new IllegalArgumentException("Shift end must be after start");
        }
        Staff staff = existing;
        if (staff == null) {
            staff = switch (role) {
                case Doctor -> new Doctor(name.trim(), gender, age, salary, start, end, login, password);
                case Receptionist -> new Receptionist(name.trim(), gender, age, salary, login, password);
                case Pharmacist -> new Pharmacist(name.trim(), gender, age, salary, login, password);
                case Accountant -> new Accountant(name.trim(), gender, age, salary, login, password);
                case Administrator -> new Administrator(name.trim(), gender, age, salary, login, password);
            };
        } else {
            accounts.remove(staff.getUserName());
            accounts.put(login, new Account(role, Integer.toString(staff.getID())));
            new ConnectUsers().write(accounts);
            staff.setName(name.trim());
            staff.setGender(gender);
            staff.setAge(age);
            staff.setSalary(salary);
            staff.setUserName(login);
            if (password != null && !password.isBlank()) staff.setPassword(password);
            if (staff instanceof Doctor d) d.setWorkingHours(start, end);
        }
        store(staff, existing == null);
    }

    private void store(Staff staff, boolean isNew) throws IOException {
        String id = Integer.toString(staff.getID());
        if (staff instanceof Doctor d) {
            saveDoctor(d);
            if (isNew) doctors.add(d);
        } else if (staff instanceof Receptionist r) {
            new ConnectReceptionist(id).write(r);
            if (isNew) receptionists.add(r);
        } else if (staff instanceof Pharmacist p) {
            new ConnectPharmacist(id).write(p);
            if (isNew) pharmacists.add(p);
        } else if (staff instanceof Accountant a) {
            new ConnectAccountant(id).write(a);
            if (isNew) accountants.add(a);
        } else if (staff instanceof Administrator a) {
            new ConnectAdministrator(id).write(a);
            if (isNew) administrators.add(a);
        }
    }
}
