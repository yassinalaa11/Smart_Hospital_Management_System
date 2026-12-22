package model.PatientsFlow;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class TimeSlot {

    private Boolean Booked;
    private LocalTime Start;
    private LocalTime End;

    private TimeSlot() {}

    public TimeSlot(Boolean Booked , LocalTime start , LocalTime end){

        this.Start=start;

        this.End = end;

        this.Booked=false;

    }

    public LocalTime getStart() {
        return Start;
    }

    public LocalTime getEnd() {
        return End;
    }

    public Boolean book(){
        if(this.Booked==true)
            return false;

        this.Booked=true;

        return true;
        
    }

    public Boolean taken(){
        return this.Booked;
    }

    public Boolean unBook(){
        if(!this.Booked)
            return false;
        this.Booked=false;
        return true;
    }

    public void changeDuration(LocalTime start,LocalTime end){
        this.Start=start;
        this.End=end;
    }

}
