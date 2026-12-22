package model.PatientsFlow;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Today's waiting line of one doctor, ordered by appointment time. Saved inside the doctor's file. */
public class DoctorQueue {
    public static class Entry {
        private int appointmentId;
        private int patientId;
        private LocalTime time;

        private Entry() {}
        private Entry(Appointment a) {
            appointmentId = a.getId();
            patientId = a.getPatientId();
            time = a.getTimeSlot().getStart();
        }
        public int getAppointmentId() { return appointmentId; }
        public int getPatientId() { return patientId; }
        public LocalTime getTime() { return time; }
    }

    private LocalDate day;
    private ArrayList<Entry> waiting = new ArrayList<>();
    private ArrayList<Integer> checkedIn = new ArrayList<>();   // appointment ids
    private int called;

    private void startToday() {
        if (LocalDate.now().equals(day)) return;
        day = LocalDate.now();
        waiting.clear();
        checkedIn.clear();
        called = 0;
    }

    public boolean push(Appointment a) {
        startToday();
        if (checkedIn.contains(a.getId())) return false;
        checkedIn.add(a.getId());
        waiting.add(new Entry(a));
        waiting.sort(Comparator.comparing(Entry::getTime));
        return true;
    }

    public Entry pop() {
        startToday();
        if (waiting.isEmpty()) return null;
        called++;
        return waiting.remove(0);
    }

    public List<Entry> waiting() { startToday(); return List.copyOf(waiting); }
    public boolean hasCheckedIn(int appointmentId) { startToday(); return checkedIn.contains(appointmentId); }
    public int called() { startToday(); return called; }
}
