package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Core.Medication;
import model.Core.Pharmacy;
import model.People.Pharmacist;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ConnectPharmacy extends Connection<Pharmacy> {

    public ConnectPharmacy  () throws IOException {
        super(Path.of("data","Pharmacy"), "Pharmacy" + ".json", new TypeReference<Pharmacy>(){});
    }

    @Override
    protected Pharmacy defaultValue() {
        return new Pharmacy();
    }

    protected File getFolder() {
        return new File("data/Pharmacy");
    }

}
