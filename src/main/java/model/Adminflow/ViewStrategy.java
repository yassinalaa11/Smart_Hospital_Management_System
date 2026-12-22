package model.Adminflow;

import model.People.Staff;

import java.util.ArrayList;

public interface ViewStrategy {

    ArrayList<Staff>getData();
    void update(Staff staff);
    void delete(Staff staff);
    void add(Staff staff);
}
