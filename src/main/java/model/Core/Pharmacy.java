package model.Core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stock and pending prescriptions. Manager saves it to data/Pharmacy/Pharmacy.json. */
public class Pharmacy {
    private Map<String, Medication> medications = new LinkedHashMap<>();
    private ArrayList<Prescription> pending = new ArrayList<>();

    public Medication addMedication(String name, double cost, int count) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (cost <= 0 || count < 0) throw new IllegalArgumentException("Price must be positive and stock not negative");
        if (medications.containsKey(name.trim())) throw new IllegalArgumentException("This medication already exists");
        Medication m = new Medication(name.trim(), cost, count);
        medications.put(m.getName(), m);
        return m;
    }

    public void restock(String name, int quantity) {
        Medication m = medications.get(name);
        if (m == null || !m.addQuantity(quantity)) throw new IllegalArgumentException("Quantity must be greater than 0");
        m.checkInstock();
    }

    public void addPrescription(Prescription p) { pending.add(p); }
    public List<Medication> getMedications() { return new ArrayList<>(medications.values()); }
    public List<Prescription> getPending() { return List.copyOf(pending); }

    /** Dispenses the oldest prescription and returns its cost. Nothing changes if stock is short. */
    public double dispenseNext() {
        if (pending.isEmpty()) throw new IllegalStateException("There are no pending prescriptions");
        Map<String, Integer> needed = new LinkedHashMap<>();
        for (Prescription.Item i : pending.get(0).getItems()) {
            needed.merge(i.getMedication(), i.getQuantity(), Integer::sum);
        }
        needed.forEach((name, quantity) -> {
            Medication m = medications.get(name);
            if (m == null || m.getCount() < quantity)
                throw new IllegalStateException("Not enough stock of " + name);
        });
        double total = 0;
        for (Map.Entry<String, Integer> e : needed.entrySet()) {
            total += medications.get(e.getKey()).cost(e.getValue());
        }
        pending.remove(0);
        return total;
    }
}
