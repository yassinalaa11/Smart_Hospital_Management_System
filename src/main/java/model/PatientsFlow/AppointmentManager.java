package model.PatientsFlow;

import model.Connections.ConnectAppointment;
import model.Core.Operation;
import model.People.Doctor;
import model.People.Patient;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Map;

/** Appointments are stored per day. Free slots = the doctor's working hours minus the booked ones. */
public class AppointmentManager {
    public Map<String, Appointment> getDayAppointments(LocalDate day) throws IOException {
        return new ConnectAppointment(day).read();
    }

    private void save(LocalDate day, Map<String, Appointment> a) throws IOException {
        new ConnectAppointment(day).write(a);
    }

    public ArrayList<TimeSlot> getFreeDoctorSlot(LocalDate date, Doctor doctor) throws IOException {
        ArrayList<TimeSlot> free = new ArrayList<>();
        if (date.isBefore(LocalDate.now())) return free;
        Map<String, Appointment> booked = getDayAppointments(date);
        for (TimeSlot slot : doctor.getTimeSlots()) {
            boolean taken = booked.values().stream().anyMatch(a -> a.getDoctorId() == doctor.getID()
                    && a.getTimeSlot().getStart().equals(slot.getStart()));
            boolean past = date.equals(LocalDate.now()) && !slot.getEnd().isAfter(LocalTime.now());
            if (!taken && !past) free.add(new TimeSlot(false, slot.getStart(), slot.getEnd()));
        }
        return free;
    }

    private boolean isFree(LocalDate date, Doctor d, TimeSlot ts) throws IOException {
        return getFreeDoctorSlot(date, d).stream().anyMatch(s -> s.getStart().equals(ts.getStart()));
    }

    private int nextId(Map<String, Appointment> a) {
        return a.keySet().stream().mapToInt(Integer::parseInt).max().orElse(0) + 1;
    }

    public boolean makeAppointment(TimeSlot ts, Operation o, Patient p, Doctor d, LocalDate date) throws IOException {
        if (ts == null || o == null || p == null || d == null || date == null)
            throw new IllegalArgumentException("Choose a patient, a doctor, a date and a time");
        if (!isFree(date, d, ts)) return false;
        Map<String, Appointment> a = getDayAppointments(date);
        int id = nextId(a);
        a.put(Integer.toString(id), new Appointment(new TimeSlot(false, ts.getStart(), ts.getEnd()), o, p, d, date, id));
        save(date, a);
        return true;
    }

    public Appointment searchApp(LocalDate date, int id) throws IOException {
        return getDayAppointments(date).get(Integer.toString(id));
    }

    public void updateAppointment(LocalDate date, int id, LocalDate newDate, TimeSlot newTs, Doctor d) throws IOException {
        Appointment app = searchApp(date, id);
        if (app == null) throw new IllegalArgumentException("Appointment doesn't exist!");
        if (date.equals(newDate) && app.getTimeSlot().getStart().equals(newTs.getStart())) return;
        if (!isFree(newDate, d, newTs)) throw new IllegalArgumentException("That time slot is not free");
        Map<String, Appointment> old = getDayAppointments(date);
        old.remove(Integer.toString(id));
        save(date, old);
        Map<String, Appointment> target = getDayAppointments(newDate);
        app.setId(nextId(target));
        app.changeAppointment(newDate, new TimeSlot(false, newTs.getStart(), newTs.getEnd()));
        target.put(Integer.toString(app.getId()), app);
        save(newDate, target);
    }

    public void closeAppointment(LocalDate date, int id) throws IOException {
        Map<String, Appointment> a = getDayAppointments(date);
        if (a.remove(Integer.toString(id)) == null)
            throw new IllegalArgumentException("Appointment doesn't exist!");
        save(date, a);
    }

    public void completeAppointment(LocalDate date, int doctorId, int patientId) throws IOException {
        Map<String, Appointment> a = getDayAppointments(date);
        a.values().stream().filter(x -> x.getDoctorId() == doctorId && x.getPatientId() == patientId
                && x.getStatus() != model.Enums.AppointmentStatus.COMPLETED).findFirst().ifPresent(Appointment::complete);
        save(date, a);
    }
}
