package app;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import model.Connections.*;
import model.Core.Department;
import model.Core.DepartmentFactory;
import model.Core.Pharmacy;
import model.Enums.Gender;
import model.Login.Account;
import model.People.*;

import java.io.IOException;
import java.time.LocalTime;
public class DataSeeder {
    /**
     * Runs at startup: creates the demo accounts when there are none. A data folder from the old
     * version has no saved passwords, so nobody can log in: it is renamed (not deleted) and rebuilt.
     */
    public static void prepare() throws IOException {
        Path data = Path.of("data");
        if (Files.exists(data.resolve("Accounts/Accounts.json"))) {
            if (!isOldFormat(data)) return;
            Path backup = Path.of("data-old-" + System.currentTimeMillis());
            Files.move(data, backup);
            Path invoices = backup.resolve("Billing/invoices.json");
            if (Files.exists(invoices)) {
                Files.createDirectories(data.resolve("Billing"));
                Files.copy(invoices, data.resolve("Billing/invoices.json"));
            }
            System.out.println("Old data folder kept as " + backup);
        }
        main(new String[0]);
    }

    private static boolean isOldFormat(Path data) throws IOException {
        for (String folder : new String[]{"Administrators", "Doctors", "Receptionist", "Pharmacists", "Accountants"}) {
            File[] files = data.resolve(folder).toFile().listFiles((dir, name) -> name.endsWith(".json"));
            if (files == null) continue;
            for (File file : files) {
                if (!Files.readString(file.toPath()).contains("\"Password\"")) return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws IOException {
        if (new java.io.File("data/Accounts/Accounts.json").exists()) {
            System.out.println("data/ already has accounts. Delete the data folder first to start over.");
            return;
        }
        Administrator admin=new Administrator("Yara", Gender.Female,25,15000,"yarahazem2001@yahoo.com","20102001");

        Receptionist rep1=new Receptionist("sameha",Gender.Female,43,5000,"sameha1@yahoo.com","1111");

        Doctor doc1=new Doctor("ahmed",Gender.Male,30,13000,LocalTime.of(10, 0), LocalTime.of(16, 0),"AhmedDoc@yahoo.com","2222");

        DepartmentFactory f=new DepartmentFactory();

        Department dep1=f.makeDepartment("Cardiology");

        dep1.addDoctor(doc1);

        Doctor doc2=new Doctor("hasnaa",Gender.Female,28,10000,LocalTime.of(10, 0), LocalTime.of(16, 0),"hasnaa1@yahoo.com","3333");

        dep1=f.makeDepartment("Pediatrics");
        dep1.addDoctor(doc2);

        Doctor doc3=new Doctor("Jana",Gender.Female,24,10000,LocalTime.of(12, 0), LocalTime.of(16, 0),"jana1@yahoo.com","4444");

        dep1=f.makeDepartment("Dermatology");
        dep1.addDoctor(doc3);

        Accountant acc1=new Accountant("hamido",Gender.Male,25,2000,"hamido1@yahoo.com","5555");

        Pharmacy pharm = new Pharmacy();
        String[] names = {"Amoxicillin 500mg", "Paracetamol 500mg", "Ibuprofen 400mg", "Omeprazole 20mg",
                "Azithromycin 250mg", "Cetirizine 10mg", "Metformin 500mg", "Vitamin D3 1000 IU"};
        double[] prices = {45, 20, 30, 55, 70, 25, 35, 90};   // sample values, change as needed
        for (int i = 0; i < names.length; i++) pharm.addMedication(names[i], prices[i], 100);

        Pharmacist pharme=new Pharmacist("lobna",Gender.Female,23,16000,"lobna1@yahoo.com","6666");

        new ConnectPharmacist(Integer.toString(pharme.getID())).write(pharme);
        new ConnectPharmacy().write(pharm);
        new ConnectAccountant(Integer.toString(acc1.getId())).write(acc1);
        new ConnectAdministrator(Integer.toString(admin.getID())).write(admin);

        new ConnectDoctor(Integer.toString(doc1.getID())).write(doc1);
        new ConnectDoctor(Integer.toString(doc2.getID())).write(doc2);
        new ConnectDoctor(Integer.toString(doc3.getID())).write(doc3);
        new ConnectReceptionist(Integer.toString(rep1.getID())).write(rep1);

    }
}