package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.People.Administrator;
import model.People.Patient;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ConnectAdministrator extends Connection<Administrator> {

    public ConnectAdministrator(String AdministratorID) throws IOException {
        super(Path.of("data", "Administrators"), AdministratorID + ".json", new TypeReference<Administrator>(){});

    }

    public ConnectAdministrator(){
        super(new TypeReference<Administrator>() {});
    };

    @Override
    protected Administrator defaultValue() {
        return null;
    }

    @Override
    protected File getFolder() {
        return new File("data/Administrators");
    }
}
