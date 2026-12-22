package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.People.Accountant;
import model.People.Patient;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ConnectAccountant extends Connection<Accountant>{

    public ConnectAccountant  (String patientID) throws IOException {
        super(Path.of("data", "Accountants"), patientID + ".json", new TypeReference<Accountant>(){});

    }

    public ConnectAccountant(){
        super(new TypeReference<Accountant>() {});
    };
    @Override
    protected Accountant defaultValue() {
        return null;
    }

    @Override
    protected File getFolder() {
        return new File("data/Accountants");
    }
}
