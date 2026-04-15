package it.unipd.dei.webapp.resource;

/**
 * Represents a genre.
 */
public class Genre extends Selectable {
  /**
   * The unique identifier of the genre
   */
  private final Integer id;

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
  public Genre(Integer id, String name) {
    super(null);
    this.id = id;
    this.name = name;
  }

  /**
   * Creates a genre with an associated id.
   * 
   * @param id
   * @param name
   * @param isSelected
   */
  public Genre(Integer id, String name, Boolean isSelected) {
    super(isSelected);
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
   * Writes the JSON representation of the movie role.
   *
   * @param jg the generator to use for writing.
   * @throws Exception if an error occurs during JSON writing.
//   */
//  @Override
//  public void writeJSON(JsonGenerator jg) throws Exception {
//    jg.writeStartObject();
//    jg.writeNumberField("id", id);
//    jg.writeStringField("name", name);
//    jg.writeEndObject();
//  }

}
