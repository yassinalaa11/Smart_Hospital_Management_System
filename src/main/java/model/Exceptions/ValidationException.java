package model.Exceptions;

import java.util.ArrayList;

public class ValidationException extends RuntimeException {
    private ArrayList<String> Errors;

    public ValidationException(ArrayList<String> errors){
        super("Validation Failed");
        this.Errors=errors;
    }
    public ArrayList<String> getErrors(){
        return Errors;
    }
}
