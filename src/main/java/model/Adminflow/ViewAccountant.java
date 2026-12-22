package model.Adminflow;

import model.Manager.Manager;
import model.People.Accountant;
import model.People.Staff;

import java.io.IOException;
import java.util.ArrayList;

public class ViewAccountant implements ViewStrategy {

    Manager manager;

    public ViewAccountant() throws IOException {
        this.manager = Manager.buildManger();
    }

    @Override
    public ArrayList<Staff> getData() {
        return new ArrayList<>(manager.getAccountants());
    }

    @Override
    public void update(Staff staff) {
        if (staff instanceof Accountant) {
            Accountant updated = (Accountant) staff;
            ArrayList<Accountant> list = manager.getAccountants();
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getId() == updated.getId()) {
                    list.set(i, updated);
                    return;
                }
            }
        }
    }

    @Override
    public void delete(Staff staff) {
        if (staff instanceof Accountant) {
            manager.getAccountants().remove((Accountant) staff);
        }
    }

    @Override
    public void add(Staff staff) {
        if (staff instanceof Accountant) {
            manager.getAccountants().add((Accountant) staff);
        }
    }
}