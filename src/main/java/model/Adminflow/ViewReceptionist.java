package model.Adminflow;

import model.Manager.Manager;
import model.People.Receptionist;
import model.People.Staff;

import java.io.IOException;
import java.util.ArrayList;

public class ViewReceptionist implements ViewStrategy {

    Manager manager;

    public ViewReceptionist() throws IOException {
        this.manager = Manager.buildManger();
    }

    @Override
    public ArrayList<Staff> getData() {
        return new ArrayList<>(manager.getReceptionists());
    }

    @Override
    public void update(Staff staff) {
        if (staff instanceof Receptionist) {
            Receptionist updated = (Receptionist) staff;
            ArrayList<Receptionist> list = manager.getReceptionists();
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
        if (staff instanceof Receptionist) {
            manager.getReceptionists().remove((Receptionist) staff);
        }
    }

    @Override
    public void add(Staff staff) {
        if (staff instanceof Receptionist) {
            manager.getReceptionists().add((Receptionist) staff);
        }
    }
}