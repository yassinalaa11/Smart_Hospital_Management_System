package model.Adminflow;

import model.Manager.Manager;
import model.People.Pharmacist;
import model.People.Staff;

import java.io.IOException;
import java.util.ArrayList;

public class ViewPharmacist implements ViewStrategy {

    Manager manager;

    public ViewPharmacist() throws IOException {
        this.manager = Manager.buildManger();
    }

    @Override
    public ArrayList<Staff> getData() {
        return new ArrayList<>(manager.getPharmacists());
    }

    @Override
    public void update(Staff staff) {
        if (staff instanceof Pharmacist) {
            Pharmacist updated = (Pharmacist) staff;
            ArrayList<Pharmacist> list = manager.getPharmacists();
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
        if (staff instanceof Pharmacist) {
            manager.getPharmacists().remove((Pharmacist) staff);
        }
    }

    @Override
    public void add(Staff staff) {
        if (staff instanceof Pharmacist) {
            manager.getPharmacists().add((Pharmacist) staff);
        }
    }
}