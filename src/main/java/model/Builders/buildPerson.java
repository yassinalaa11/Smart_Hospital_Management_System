package model.Builders;

import model.Enums.Gender;
import model.Exceptions.ValidationException;
import model.People.Person;

import java.util.ArrayList;

public class buildPerson {

    private String Name;
    private int Age;
    private Gender gender;
    private ArrayList<String>Errors;
    public void setAge(int age) {
        Age = age;
    }

    public void setName(String name) {
        Name = name;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Person build(){
            if(Name==null||Name.trim().isEmpty())
                Errors.add("Name");
            if(Age<=0)
                Errors.add("Age");
            if(gender==null)
                Errors.add("Gender");
            if(Errors.isEmpty())
                return new Person(Name,gender,Age);
            throw  new ValidationException(Errors);
    }



}
