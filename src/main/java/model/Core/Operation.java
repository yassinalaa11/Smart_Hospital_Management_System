package model.Core;

import model.Enums.OperationsNames;

public class Operation implements Priceable {
    private double price;
    private OperationsNames name;

    private Operation() {}

    public OperationsNames getName() { return name; }

    public Operation(OperationsNames name) {
        this.name = name;
        if(name == OperationsNames.check_up)
            price = 250.0;
        if(name == OperationsNames.Operation)
            price = 15000.0;
        if(name == OperationsNames.Radiology)
            price = 360.0;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double cost(int quantity){
        return price;
    }
}
