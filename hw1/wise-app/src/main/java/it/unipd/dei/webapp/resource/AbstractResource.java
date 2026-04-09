package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Abstract base class for all REST resources in the application.
 * It provides the common infrastructure for JSON serialization, setting up
 * the JSON factory and handling standard I/O validation and logging.
 */
public abstract class AbstractResource implements Resource {
    /**
     * A Logger available for all subclasses to track serialization events or errors.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractResource.class,
            StringFormatterMessageFactory.INSTANCE);

    private static final ObjectMapper MAPPER = new ObjectMapper();


    /**
     * The JSON factory used to create JSON generators and parsers.
     * Configured to not close underlying streams automatically to support Servlet environments.
     */
    protected static final JsonFactory JSON_FACTORY;

    static {
        // Set up the JSON factory
        JSON_FACTORY = new JsonFactory();

        // Prevent the generator from automatically closing the underlying target (OutputStream)
        // This is necessary for servlets, as Tomcat manages the Response OutputStream lifecycle.
        JSON_FACTORY.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);

        // Prevent the parser from automatically closing the underlying source (InputStream)
        JSON_FACTORY.disable(JsonParser.Feature.AUTO_CLOSE_SOURCE);

        LOGGER.debug("JSON factory successfully setup.");
    }

    /**
     * Public entry point defined by the {@link Resource} interface.
     * Validates the output stream and manages high-level error handling and logging.
     *
     * @param out the output stream where the JSON data will be written.
     * @throws IOException if the stream is null or if an error occurs during serialization.
     */
    @Override
    public void toJSON(final OutputStream out) throws IOException {

        if (out == null) {
            LOGGER.error("The output stream cannot be null.");
            throw new IOException("The output stream cannot be null.");
        }

        try {
            writeJSON(out);
        } catch (Exception e) {
            LOGGER.error("Unable to serialize the resource to JSON.", e);
            throw new IOException("Unable to serialize the resource to JSON.", e);
        }

    }

    /**
     * Internal bridge method that creates a {@link JsonGenerator} and ensures it is flushed.
     * This is protected as it is an internal part of the resource.
     *
     * @param out the output stream where the JSON data will be written.
     * @throws Exception if any error occurs during the specific serialization logic.
     */
    protected void writeJSON(OutputStream out) throws Exception {
        LOGGER.warn("Serializing resource to JSON...");
        try (JsonGenerator jg = JSON_FACTORY.createGenerator(out)) {
//            writeJSON(jg);
            MAPPER.writeValue(jg, this);
            LOGGER.warn("Exported JSON: %s", MAPPER.writeValueAsString(this));

            jg.flush();
        }
    }

//    /**
//     * Writes the fields of this resource to an existing {@link JsonGenerator}.
//     * This method is public to allow for nested serialization (e.g., a list of resources).
//     *
//     * @param jg the generator to use for writing JSON content.
//     * @throws Exception if an error occurs during field writing.
//     */
//    protected abstract void writeJSON(JsonGenerator jg) throws Exception;
}