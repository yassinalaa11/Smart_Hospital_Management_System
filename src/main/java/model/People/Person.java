package model.People;

import model.Enums.Gender;

import java.util.ArrayList;

public class Person {

    private String Name;
    private int Age;
    private Gender gender;
    protected transient ArrayList<String> Errors = new ArrayList<>();
    protected Person() {}

    public Person(String name, Gender gender, int age) {
        if(gender==null)
            Errors.add("Gender");
        else
            this.gender = gender;

        if(age<=0) {
            Errors.add("Age");
        }
        else
            this.Age=age;

        if(name.trim().isBlank())
            Errors.add("Name");
        else

            Name = name;

    }

    public Boolean setName(String name) {
        if(name==null)
            return false;
        Name = name;
        return true;
    }

    public Boolean setGender(Gender gender) {
        if(gender==null)
            return false;
        this.gender = gender;
        return true;
    }

    public Boolean setAge(int age) {
        if(age<=0)
            return false;
        Age = age;
        return true;
    }

    public String getName() {
        return Name;
    }

    public int getAge() {
        return Age;
    }

    public Gender getGender() {
        return gender;
    }
}
