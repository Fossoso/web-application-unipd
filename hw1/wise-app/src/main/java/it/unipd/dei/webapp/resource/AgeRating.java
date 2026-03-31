package it.unipd.dei.webapp.resource;

/**
 * Represents an age classification.
 */
public class AgeRating {
  /**
   * The unique identifier of the classification
   */
  private final Long id;

  /**
   * The name of the classification
   */
  private final String name;

  /**
   * The description of the classification
   */
  private final String description;

  /**
   * Creates an age classification with an associated id.
   * 
   * @param id the unique identifier.
   * @param name the name.
   * @param description the description.
   */
  public AgeRating(Long id, String name, String description) {
    this.id = id;
    this.name = name;
    this.description = description;
  }

  /**
   * Creates an age classification.
   * 
   * @param name the name.
   * @param description the description.
   */
  public AgeRating(String name, String description) {
    this(null, name, description);
  }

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
