package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.People.Doctor;
import model.People.Patient;


import java.io.File;
import java.io.IOException;
import java.nio.file.Path;


public class ConnectDoctor extends Connection<Doctor> {

    public  ConnectDoctor (String DoctorID) throws IOException {
        super(Path.of("data", "Doctors"), DoctorID + ".json", new TypeReference<Doctor>(){});

    }

    public ConnectDoctor(){
        super(new TypeReference<Doctor>() {});
    };

    @Override
    protected File getFolder() {
        return new File("data/Doctors");
    }

    @Override
    protected Doctor defaultValue() {
        return null;
    }

    }
