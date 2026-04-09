package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * Represents a Category.
 */
public class Category extends AbstractResource {
    /**
     * The unique identifier of the category.
     */
    private final Integer id;

    /**
     * The name of the category.
     */
    private final String name;

    /**
     * The description of the category.
     */
    private final String description;

    /**
     * Creates a category with an associated id.
     *
     * @param id          the unique identifier.
     * @param name        the name.
     * @param description the description.
     */
    public Category(Integer id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /**
     * Creates a category without an associated id.
     *
     * @param name        the name.
     * @param description the description.
     */
    public Category(String name, String description) {
        this(null, name, description);
    }

    /**
    * Creates a category with only name.
     *
     * @param id   the unique identifier.
     * @param name the name.
     */
    public Category(Integer id, String name) { 
        this(id, name, null); 
    }

    /**
     * Returns the id.
     *
     * @return the id.
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returns the name.
     *
     * @return the name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description.
     *
     * @return the description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Writes the JSON representation of the movie role.
     *
     * @param jg the generator to use for writing.
     * @throws Exception if an error occurs during JSON writing.
     */
//    @Override
//    public void writeJSON(JsonGenerator jg) throws Exception {
//        jg.writeStartObject();
//        jg.writeNumberField("id", id);
//        jg.writeStringField("name", name);
//        jg.writeStringField("description", description);
//        jg.writeEndObject();
//    }
}
