package model.People;

import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.Permissions;
import model.Enums.Role;
import model.Exceptions.ValidationException;
import model.Login.Account;
import model.PatientsFlow.DoctorQueue;
import model.PatientsFlow.TimeSlot;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class Doctor extends Staff{

    private  static ArrayList<Permissions>permissions=new ArrayList<>(
            Arrays.asList(Permissions.Home,Permissions.Consultations,Permissions.PatientQueue)
    );
    private  int ID;
    private static int count;
    private ArrayList<TimeSlot> timeSlots = new ArrayList<>();
    private DoctorQueue patients = new DoctorQueue();
    private LocalTime start;
    private LocalTime end;
    private Integer currentPatientId;
    private Boolean Active;

    private Doctor() {}

    /** Keeps new IDs above the ones already saved on disk. */
    public static void syncIds(int highest) { count = Math.max(count, highest); }

    public Doctor(String name, Gender gender, int age, double salary,
                   LocalTime start,LocalTime end,String UserName,String Password) throws IOException {
        super(name, gender, age, salary,UserName,Password);
        count++;
        this.ID =count;
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);

        this.start = start;
        this.end = end;
        int hours = end.getHour() - start.getHour();
        for(int i = 0; i < hours ; ++i){
            this.timeSlots.add(new TimeSlot(false,start,start.plusHours(1)));
            start=start.plusHours(1);
        }

        Map<String , Account> accounts = new ConnectUsers().read();
        accounts.put(UserName , new Account(Role.Doctor , Integer.toString(ID)));
        new ConnectUsers().write(accounts);

        this.Active=true;
    }

    public static ArrayList<Permissions> getPermissions() {
        return permissions;
    }

    public LocalTime getEnd() {
        return end;
    }

    public LocalTime getStart() {
        return start;
    }
    public DoctorQueue getPatients() {
        return patients;
    }

    public void setPatients(DoctorQueue patients) {
        this.patients = patients;
    }

    public ArrayList<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public static int getCount() {
        return count;
    }

    public int getID() {
        return ID;
    }

    public Boolean getStatus(){
        return this.Active;
    }

    public void changeActive(Boolean active){
        this.Active=active;
    }
    public Integer getCurrentPatientId() { return currentPatientId; }
    public void setCurrentPatientId(Integer id) { currentPatientId = id; }

    public void setWorkingHours(LocalTime from, LocalTime to) {
        start = from;
        end = to;
        timeSlots = new ArrayList<>();
        for (int hour = from.getHour(); hour < to.getHour(); hour++) {
            timeSlots.add(new TimeSlot(false, LocalTime.of(hour, 0), LocalTime.of(hour, 0).plusHours(1)));
        }
    }

    @Override
    protected java.util.List<Permissions> permissionList() { return permissions; }
}

