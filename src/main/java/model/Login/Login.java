package model.Login;

import model.Connections.*;
import model.Enums.Role;
import model.People.Staff;

import java.io.IOException;


public class Login {
    private Staff loadStaff(Role role, String id) throws IOException {
        switch (role) {
            case Doctor:
                return new ConnectDoctor(id).read();
            case Receptionist:
                return new ConnectReceptionist(id).read();
            case Administrator:
                return new ConnectAdministrator(id).read();
            case Accountant:
                return new ConnectAccountant(id).read();
            case Pharmacist:
                return new ConnectPharmacist(id).read();
            default:
                throw new IllegalStateException("No login for role: " + role);
        }
    }

    public Staff login(String username, String password, Role selected) throws IOException {
        Account account = new ConnectUsers().read().get(username);
        if (account == null || account.role() != selected) {
            throw new IllegalArgumentException("Wrong username or role!");
        }
        Staff user = loadStaff(account.role(), account.staffId());
        if (user == null) throw new IllegalStateException("No staff record for this account");
        if (!user.checkPassword(password)) throw new IllegalArgumentException("Wrong Password!");
        return user;
    }
}