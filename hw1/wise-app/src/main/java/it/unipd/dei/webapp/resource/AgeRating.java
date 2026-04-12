package it.unipd.dei.webapp.resource;

/**
 * Represents an age classification.
 */
public class AgeRating extends AbstractResource {
  /**
   * The unique identifier of the classification
   */
  private final Integer id;

  /**
   * The name of the classification
   */
  private final String name;

  /**
   * The description of the classification
   */
  private final String description;

  /**
   * A flag indicating whether a warning is required before viewing
   */
  private final boolean restricted;

  /**
   * Creates an age classification with an associated id.
   * 
   * @param id the unique identifier.
   * @param name the name.
   * @param description the description.
   * @param restricted the restriction flag.
   */
  public AgeRating(Integer id, String name, String description, boolean restricted) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.restricted = restricted;
  }

  /**
   * Creates an age classification.
   * 
   * @param name the name.
   * @param description the description.
   * @param restricted the restriction flag.
   */
  public AgeRating(String name, String description, boolean restricted) {
    this(null, name, description, restricted);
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
   * Indicates whether a warning is needed or not.
   * 
   * @return {@code true} if a warning is needed, {@code false} otherwise.
   */
  public boolean isRestricted() {
    return restricted;
  }
}
