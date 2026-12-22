package model.Core;

import model.People.Doctor;
import model.People.Patient;

import javax.print.Doc;
import javax.xml.namespace.QName;
import java.util.ArrayList;

public class Department {

    private String Name;
    private ArrayList<Doctor> Doctors = new ArrayList<>();

    protected Department(String Name){
        this.Name= Name;
    }

    public Boolean addDoctor(Doctor doc){
        if(doc==null)
            return false;
        Doctors.add(doc);
        return true;
    }

    public String getName() {
        return Name;
    }

    public ArrayList<Doctor> viewDoctors() {
        return Doctors;
    }

    public ArrayList<Doctor> searchDoctor(String Name){

        ArrayList<Doctor>result=new ArrayList<Doctor>();
        if(Doctors==null)
            return result;
        else if(Name==null||Name.trim().isEmpty()){
            result.addAll(Doctors);
            return result;
        }
        else{
            for(Doctor doc:Doctors){
                String docName=doc.getName();
                if(docName.contains(Name)&&doc.getStatus())
                    result.add(doc);
            }
            return result;
        }

    }

    public Boolean removeDoctor(String Name){
        if(Name==null)
            return false;
        ArrayList<Doctor> d =searchDoctor(Name);
        d.get(0).changeActive(false);
        return true;
    }

}
