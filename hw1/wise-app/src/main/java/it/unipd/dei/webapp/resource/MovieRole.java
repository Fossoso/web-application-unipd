package it.unipd.dei.webapp.resource;

/**
 * Represents a movie role.
 */
public class MovieRole {
  /**
   * The unique identifier of the role
   */
  private final Long id;

  /**
   * The name of the role
   */
  private final String name;

  /**
   * Creates a role with an associated id.
   * 
   * @param id the unique identifier.
   * @param name the name.
   */
  public MovieRole(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * Creates a movie role.
   * 
   * @param name the name.
   */
  public MovieRole(String name) {
    this(null, name);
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
}
