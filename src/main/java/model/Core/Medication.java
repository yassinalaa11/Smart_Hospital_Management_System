package model.Core;

import model.Exceptions.ValidationException;

import java.util.ArrayList;
import java.util.Map;

public class Medication implements Priceable{
    private String Name;
    private double cost;
    private int count;
    private boolean Instock;
    private transient ArrayList<String> Errors = new ArrayList<>();
        private Medication() {}

    protected Medication(String name, double cost, int count){
        if(name==null)
            Errors.add("Name");
        else
            this.Name=name;
        if(cost<=0)
            Errors.add("Cost");
        else
            this.cost=cost;
        if(count<0)
            Errors.add("Count");
        else
            this.count=count;
        if(!Errors.isEmpty())
            throw new ValidationException(Errors);
        if(count!=0)
            this.Instock=true;
        else
            this.Instock=false;
    }

    public String getName() {
        return Name;
    }

    public boolean isInstock() {
        return Instock;
    }

    public int getCount() {
        return count;
    }

    public double getCost() {
        return cost;
    }

    public Boolean setName(String name) {
        if(name==null)
            return false;
        Name = name;
        return true;
    }

    public Boolean checkInstock() {
        this.Instock=this.count>0;
        return this.Instock;
    }

    public Boolean addQuantity(int count) {
        if(count<=0)
            return false;
        this.count += count;
        return true;
    }

    public Boolean setCost(double cost) {
        if(cost<=0)
            return false;
        this.cost = cost;
        return true;
    }

    public int getAvailable(int quantity){

        if(this.count<=quantity)
            return count;

        return quantity;
    }

    public Boolean costStock(int quantity){
        this.count-=quantity;
        return true;
    }
    @Override
    public double cost(int quantity){
        int taken = getAvailable(quantity);
        costStock(taken);
        checkInstock();
        return taken * this.cost;
    }

    public double getChange(int quantity){
        if(this.count<quantity)
            return quantity-this.count;
        return 0;
    }
}
