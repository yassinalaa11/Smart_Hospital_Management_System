package model.Connections;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.People.Accountant;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;


public abstract class Connection<T> {
    private final ObjectMapper mapper;

    private  Path databaseFile;
    private  TypeReference<T> valueType;

    protected Connection(TypeReference<T> typeRef){
        mapper = newMapper();
        valueType=typeRef;

    };

    protected Connection(Path filePath, String filename ,TypeReference<T> typeRef) throws IOException {
        this.valueType = typeRef;

        mapper = newMapper();

        databaseFile = filePath.resolve(filename);
    }
    // save the fields themselves (including private ones such as the password), not the getters
    private static ObjectMapper newMapper() {
        ObjectMapper m = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        m.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        m.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        return m;
    }
    protected abstract File getFolder();
    protected abstract T defaultValue();

    public final T read() throws IOException {
        if (Files.notExists(databaseFile) || Files.size(databaseFile) == 0) {
            return defaultValue();
        }
        return mapper.readValue(databaseFile.toFile(), valueType);
    }

    public final void write(T data) throws IOException {
        Path parent = databaseFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writerFor(valueType).writeValue(databaseFile.toFile(), data);
    }

    public ArrayList<T> loadAll() throws IOException {
        ArrayList<T>results=new ArrayList<>();
        File folder=this.getFolder();
        if(folder==null)
            return results;
        if(!folder.exists())
            Files.createDirectories(folder.toPath());

        File[] files=folder.listFiles((dir, name) -> name.endsWith(".json"));
        for(File f:files){
            T item=mapper.readValue(f,valueType);
            results.add(item);
        }
        return results;
    }

}
