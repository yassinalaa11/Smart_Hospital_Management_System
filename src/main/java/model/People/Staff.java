package model.People;

import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.Permissions;
import model.Exceptions.ValidationException;
import model.Login.Account;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

public abstract class Staff extends Person{

    private Boolean LogedIn;
    private double Salary;
    private String UserName;
    private String Password;
    protected Staff() {}

    public Staff(String name, Gender gender, int age,double salary,String UserName,String Password) throws IOException {
        super(name, gender, age);
        this.LogedIn=false;
        if(salary<=0)
            Errors.add("Salary");
        else
            this.Salary=salary;
        if (!this.Errors.isEmpty()) {
            throw new ValidationException(Errors);
        }
        this.UserName=UserName;
        this.Password=Password;
    }

    public abstract int getID();
    protected abstract java.util.List<model.Enums.Permissions> permissionList();

    public boolean hasPermission(model.Enums.Permissions p) {
        return p != null && permissionList().contains(p);
    }
    public double getSalary() { return Salary; }
    public String getUserName() { return UserName; }
    public void setUserName(String userName) { UserName = userName; }
    public void setPassword(String password) { Password = password; }

    public Boolean setSalary(double salary) {
        if(salary<=0)
            return false;
        Salary = salary;

        return true;
    }

    public boolean checkPassword(String password) {
        return Password != null && Password.equals(password);
    }


    public void setLogedIn(Boolean logedIn) {
        LogedIn = logedIn;
    }
}
