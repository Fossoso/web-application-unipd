package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * A generic container for a collection of resources.
 * It serializes the collection as a JSON object containing a "resource-list" array.
 *
 * @param <T> the type of resource contained in the list, must extend {@link AbstractResource}.
 */
public final class ResourceList<T extends AbstractResource> extends AbstractResource {

    /**
     * The list of resources to be serialized.
     */
    private final Iterable<T> list;

    /**
     * Creates a new resource list.
     *
     * @param list the iterable collection of resources.
     * @throws NullPointerException if the provided list is null.
     */
    public ResourceList(final Iterable<T> list) {
        if (list == null) {
            LOGGER.error("Resource list cannot be null.");
            throw new NullPointerException("Resource list cannot be null.");
        }
        this.list = list;
    }

    /**
     * Serializes the entire list into an existing generator.
     * Iterates through all elements and calls their respective {@code writeJSON} methods.
     *
     * @param jg the generator to use for writing.
     * @throws Exception if an error occurs during the serialization of any element.
     */
    @Override
    public void writeJSON(JsonGenerator jg) throws Exception {
        jg.writeStartObject();
        jg.writeArrayFieldStart("resource-list");

        for (final T resource : list) {
            if (resource != null) {
                // Delegation: every child resource handles its own JSON fields
                resource.writeJSON(jg);
            }
        }

        jg.writeEndArray();
        jg.writeEndObject();
    }
}