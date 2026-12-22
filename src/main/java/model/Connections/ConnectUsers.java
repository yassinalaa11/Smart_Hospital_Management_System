package model.Connections;


import com.fasterxml.jackson.core.type.TypeReference;
import model.Login.Account;
import model.PatientsFlow.Appointment;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ConnectUsers extends Connection<Map<String , Account>> {
    public ConnectUsers () throws IOException {

        super(Path.of("data", "Accounts"), "Accounts" + ".json",
                new TypeReference<Map<String , Account>>() {});

    }

    @Override
    protected File getFolder() {
        return new File("data/Accounts");
    }

    protected  Map<String , Account> defaultValue(){
        return new HashMap<>();
    };

}
