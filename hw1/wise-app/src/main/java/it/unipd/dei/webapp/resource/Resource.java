package it.unipd.dei.webapp.resource;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Represents a resource able to serialize itself to JSON.
 */
public interface Resource {
    /**
     * Writes the JSON representation of the {@code Resource} to the provided {@code OutputStream}.
     * 
     * @param out the target output stream.
     * @throws IOException if an error occurs during serialization.
     */
    void toJSON(OutputStream out) throws IOException;
}
