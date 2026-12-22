package model.Adminflow;

import model.Manager.Manager;
import model.People.Doctor;
import model.People.Staff;

import java.io.IOException;
import java.util.ArrayList;

public class ViewDoctor implements ViewStrategy {

    Manager manager;

    public ViewDoctor() throws IOException {
        this.manager = Manager.buildManger();
    }

    @Override
    public ArrayList<Staff> getData() {
        return new ArrayList<>(manager.getDoctors());
    }

    @Override
    public void update(Staff staff) {
        if (staff instanceof Doctor) {
            Doctor updated = (Doctor) staff;
            ArrayList<Doctor> list = manager.getDoctors();
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getID() == updated.getID()) {
                    list.set(i, updated);
                    return;
                }
            }
        }
    }

    @Override
    public void delete(Staff staff) {
        if (staff instanceof Doctor) {
            manager.getDoctors().remove((Doctor) staff);
        }
    }

    @Override
    public void add(Staff staff) {
        if (staff instanceof Doctor) {
            manager.getDoctors().add((Doctor) staff);
        }
    }
}