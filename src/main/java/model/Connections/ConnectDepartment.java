package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Core.Department;
import model.Core.Medication;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ConnectDepartment extends Connection<Department> {

    public ConnectDepartment  (String Name) throws IOException {
        super(Path.of("data","Departments"), Name + ".json", new TypeReference<Department>(){});
    }

    @Override
    protected Department defaultValue() {
        return null;
    }

    protected File getFolder() {
        return new File("data/Medication");
    }

}
