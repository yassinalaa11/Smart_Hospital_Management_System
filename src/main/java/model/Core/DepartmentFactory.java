package model.Core;

import java.util.HashMap;
import java.util.Map;

public class DepartmentFactory {

    private static Map<String,Department>Cash=new HashMap<>();

    public  Department makeDepartment(String Name){
        Department m=Cash.get(Name);
        if(m==null) {
            m = new Department(Name);
            Cash.put(Name,m);
        }
        return m;
    }

}
