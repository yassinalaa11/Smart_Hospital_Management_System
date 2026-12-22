package model.People;

import model.Enums.Permissions;
import java.util.List;
import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.Role;
import model.Exceptions.ValidationException;
import model.Login.Account;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Pharmacist extends Staff{
    private int ID;
    private static int count;

    private Pharmacist() {}

    /** Keeps new IDs above the ones already saved on disk. */
    public static void syncIds(int highest) { count = Math.max(count, highest); }

    public Pharmacist(String name, Gender gender, int age, double salary,
                      String UserName, String Password) throws IOException {
        super(name, gender, age, salary, UserName, Password);
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);
        count++;
        this.ID = count;

        Map<String , Account> accounts = new ConnectUsers().read();
        accounts.put(UserName , new Account(Role.Pharmacist , Integer.toString(ID)));
        new ConnectUsers().write(accounts);
    }

    public int getID() {
        return ID;
    }

    @Override
    protected java.util.List<Permissions> permissionList() { return List.of(Permissions.Home, Permissions.Pharmacy); }
}

