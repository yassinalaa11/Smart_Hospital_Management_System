package model.People;

import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.Permissions;
import model.Enums.Role;
import model.Exceptions.ValidationException;
import model.Login.Account;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Accountant extends Staff {

    private int id;
    private static int cnt = 0;

    private static List<Permissions> PERMISSIONS = List.of(
            Permissions.Home,
            Permissions.Billing,
            Permissions.Reports
    );

    @Override
    public int getID() { return id; }

    public int getId() {
        return id;
    }

    private Accountant() {}

    /** Keeps new IDs above the ones already saved on disk. */
    public static void syncIds(int highest) { cnt = Math.max(cnt, highest); }

    public Accountant(String name, Gender gender, int age, double salary, String UserName, String Password) throws IOException {
        super(name, gender, age, salary,UserName,Password);
        if (Errors != null && !Errors.isEmpty()) {
            throw new ValidationException(Errors);
        }

        id = ++cnt;

        Map<String , Account> accounts = new ConnectUsers().read();
        accounts.put(UserName , new Account(Role.Accountant , Integer.toString(id)));
        new ConnectUsers().write(accounts);
    }

    public static List<Permissions> getPermissions() {
        return PERMISSIONS;
    }

    @Override
    protected java.util.List<Permissions> permissionList() { return PERMISSIONS; }
}
