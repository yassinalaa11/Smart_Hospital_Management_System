package model.People;


import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.OperationsNames;
import model.Enums.Permissions;
import model.Enums.Role;
import model.Exceptions.ValidationException;
import model.Login.Account;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
public class Receptionist extends Staff{

    private int ID;
    private static int cnt = 0;

    private  static ArrayList<Permissions>permissions=new ArrayList<>(
            Arrays.asList(Permissions.Home,Permissions.PatientQueue,Permissions.Patient,Permissions.Appointments)
    );

    public static ArrayList<Permissions> getPermissions() {
        return permissions;
    }

    private Receptionist() {}

    /** Keeps new IDs above the ones already saved on disk. */
    public static void syncIds(int highest) { cnt = Math.max(cnt, highest); }

    public Receptionist(String name, Gender gender, int age, double salary, String UserName, String Password) throws IOException {
        super(name, gender, age, salary,UserName,Password);
        ID = ++cnt;
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);
        Map<String , Account> accounts = new ConnectUsers().read();
        accounts.put(UserName , new Account(Role.Receptionist , Integer.toString(ID)));
        new ConnectUsers().write(accounts);
    }

    public int getID() {
        return ID;
    }
    @Override
    protected java.util.List<Permissions> permissionList() { return permissions; }
}

