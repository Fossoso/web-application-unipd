package it.unipd.dei.webapp.resource;

/**
 * Represents a Category.
 */
public class Category {
    /**
     * The unique identifier of the category.
     */
    private final Long id;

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
    public Category(Long id, String name, String description) {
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

//    /**
//     * Creates a category with only name.
//     *
//     * @param id   the unique identifier.
//     * @param name the name.
//     */
//    public Category(Long id, String name) { this(null, name, null); }

    /**
     * Returns the id.
     *
     * @return the id.
     */
    public Long getId() {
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
}