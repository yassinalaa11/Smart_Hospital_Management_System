package model.PatientsFlow;

import model.Core.Operation;
import model.Enums.AppointmentStatus;
import model.Exceptions.ValidationException;
import model.People.Doctor;
import model.People.Patient;

import java.time.LocalDate;
import java.util.ArrayList;

public class Appointment {

    private TimeSlot timeSlot;

    private LocalDate Date;

    private int doctorId;
    private int patientId;
    private transient Doctor doctor;

    private transient Patient patient;

    private Operation operation;

    private AppointmentStatus status;

    transient ArrayList<String> Errors = new ArrayList<>();

    private int id;

    public Appointment(){};

    public Appointment(TimeSlot timeSlot, Operation operation, Patient patient, Doctor doctor, LocalDate date,int id) {
        if(timeSlot==null)
            Errors.add("TimeSlot");
        else{
            this.timeSlot = timeSlot;
            this.timeSlot.book();
        }
        if(operation==null)
            Errors.add("Operation");
        else
            this.operation = operation;
        if(patient==null)
            Errors.add("Patient");
        else
            this.patient = patient;
        if(doctor==null)
            Errors.add("Doctor");
        else
            this.doctor = doctor;
        if(date==null)
            Errors.add("Date");
        else
            Date = date;
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);
        this.status=AppointmentStatus.SCHEDULED;
        this.doctorId = doctor.getID();
        this.patientId = patient.getPatientID();
        this.id=id;
    }

    public int getDoctorId() { return doctorId; }
    public int getPatientId() { return patientId; }
    /** The file only stores the IDs; the objects are attached after loading. */
    public void attach(Doctor d, Patient p) { doctor = d; patient = p; }
    public void complete() { status = AppointmentStatus.COMPLETED; }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Boolean changeAppointment (LocalDate date, TimeSlot timeSlot){
        this.Date=date;
        this.timeSlot=timeSlot;
        this.timeSlot.book();
        return true;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public Operation getOperation() {
        return operation;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getDate() {
        return Date;
    }

    public void cancelAppointment(){
        this.timeSlot.unBook();
        this.status=AppointmentStatus.CANCELLED;
    }

}
