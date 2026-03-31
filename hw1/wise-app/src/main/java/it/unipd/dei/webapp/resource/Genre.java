package it.unipd.dei.webapp.resource;

/**
 * Represents a genre.
 */
public class Genre {
  /**
   * The unique identifier of the genre
   */
  private final Long id;

  /**
   * The name of the genre
   */
  private final String name;

  /**
   * Creates a genre with an associated id.
   * 
   * @param id the unique identifier.
   * @param name the name.
   */
  public Genre(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * Creates a genre.
   * 
   * @param name the name.
   */
  public Genre(String name) {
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
