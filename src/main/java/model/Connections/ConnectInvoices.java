package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Billing.Invoice;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class ConnectInvoices extends Connection<ArrayList<Invoice>> {

    public ConnectInvoices() throws IOException {
        super(Path.of("data", "Billing"), "invoices.json",
                new TypeReference<ArrayList<Invoice>>() {});
    }

    @Override
    protected ArrayList<Invoice> defaultValue() {
        return new ArrayList<>();
    }

    @Override
    protected File getFolder() {
        return new File("data/Billing");
    }

}