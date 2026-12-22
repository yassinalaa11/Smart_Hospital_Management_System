package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.People.Doctor;
import model.People.Patient;
import model.People.Receptionist;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ConnectReceptionist extends Connection<Receptionist> {

    public  ConnectReceptionist (String ReceptionistID) throws IOException {
        super(Path.of("data", "Receptionist"), ReceptionistID + ".json", new TypeReference<Receptionist>(){});

    }

    public ConnectReceptionist(){
        super(new TypeReference<Receptionist>() {});
    };

    @Override
    protected File getFolder() {
        return new File("data/Receptionist");
    }

    @Override
    protected Receptionist defaultValue() {
        return null;
    }

}
