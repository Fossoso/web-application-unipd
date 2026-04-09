package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * Represents a movie role.
 */
public class MovieRole extends AbstractResource {
  /**
   * The unique identifier of the role
   */
  private final Integer id;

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
  public MovieRole(Integer id, String name) {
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
   */
//  @Override
//  public void writeJSON(JsonGenerator jg) throws Exception {
//    jg.writeStartObject();
//    jg.writeNumberField("id", id);
//    jg.writeStringField("name", name);
//    jg.writeEndObject();
//  }
}
