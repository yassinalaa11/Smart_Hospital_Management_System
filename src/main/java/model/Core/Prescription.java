package model.Core;

import java.util.ArrayList;
import java.util.List;

public class Prescription {
    public static class Item {
        private String medication;
        private int quantity;
        private String dosage;

        private Item() {}
        public Item(String medication, int quantity, String dosage) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than 0");
            this.medication = medication;
            this.quantity = quantity;
            this.dosage = dosage == null ? "" : dosage.trim();
        }
        public String getMedication() { return medication; }
        public int getQuantity() { return quantity; }
        public String getDosage() { return dosage; }

        @Override
        public String toString() {
            return medication + " x" + quantity + (dosage.isEmpty() ? "" : " (" + dosage + ")");
        }
    }

    private String patientName;
    private ArrayList<Item> items = new ArrayList<>();

    private Prescription() {}
    public Prescription(String patientName, List<Item> items) {
        this.patientName = patientName;
        this.items.addAll(items);
    }
    public String getPatientName() { return patientName; }
    public List<Item> getItems() { return List.copyOf(items); }
}
