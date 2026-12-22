package model.People;

import model.Adminflow.ViewStrategy;
import model.Connections.ConnectAccountant;
import model.Connections.ConnectDoctor;
import model.Connections.ConnectReceptionist;
import model.Connections.ConnectUsers;
import model.Enums.Gender;
import model.Enums.Permissions;
import model.Enums.Role;
import model.Exceptions.ValidationException;
import model.Login.Account;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class Administrator extends Staff {

    private static  ArrayList<Permissions>permissions=new ArrayList<>(Arrays.asList(Permissions.Home,Permissions.Patient,Permissions.Appointments,
            Permissions.PatientQueue,Permissions.Billing,Permissions.Pharmacy,Permissions.Reports));

    private static final List<Permissions> ALL = List.of(Permissions.values());
    private int ID;

    private static int cnt=0;

    private transient ViewStrategy view;

    private Administrator() {}

    /** Keeps new IDs above the ones already saved on disk. */
    public static void syncIds(int highest) { cnt = Math.max(cnt, highest); }

    public Administrator(String name, Gender gender, int age, double salary, String UserName,
                         String Password) throws IOException {
        super(name, gender, age, salary, UserName, Password);
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);
        cnt++;
        this.ID = cnt;

        Map<String , Account> accounts = new ConnectUsers().read();
        accounts.put(UserName , new Account(Role.Administrator , Integer.toString(ID)));
        new ConnectUsers().write(accounts);
    }

    public static void setPermissions(ArrayList<Permissions> permissions) {
        Administrator.permissions = permissions;
    }




    public void setView(ViewStrategy view) {
        this.view = view;
    }

    public ArrayList<Staff>viewStaff(){
        if(view==null)
            return new ArrayList<>();
        return view.getData();
    }

    public void updateStaff(Staff person){
        if(view!=null&&person!=null)
            view.update(person);
    }

    public void deleteStaff(Staff person){
        if(view!=null&&person!=null)
            view.delete(person);
    }

    public void addStaff(Staff person){
        if(view!=null&&person!=null)
            view.add(person);
    }

    public int getID() {
        return ID;
    }

    public ViewStrategy getView() {
        return view;
    }

    @Override
    protected java.util.List<Permissions> permissionList() { return ALL; }
}

