package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import javafx.util.Pair;
import model.Core.Medication;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ConnectMedication extends Connection<Pair<Medication,Integer>>{

    public ConnectMedication  (String Name) throws IOException {
        super(Path.of("data","Medication"), Name + ".json", new TypeReference<Pair<Medication , Integer>>(){});
    }

    @Override
    protected Pair<Medication , Integer> defaultValue() {
        return new Pair<>(null, 0);
    }

    protected File getFolder() {
        return new File("data/Medication");
    }

}
