package model.Connections;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.PatientsFlow.Appointment;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class ConnectAppointment extends Connection<Map<String , Appointment>> {


        public ConnectAppointment  (LocalDate AppointmentsDay) throws IOException{

                super(Path.of("data", "Appointments"), AppointmentsDay.toString() + ".json",
                        new TypeReference<Map<String , Appointment>>() {
                });

        }

        @Override
        protected File getFolder() {
                return new File("data/Appointments");
        }

        protected  Map<String , Appointment> defaultValue(){
                return new HashMap<>();
        };
}
