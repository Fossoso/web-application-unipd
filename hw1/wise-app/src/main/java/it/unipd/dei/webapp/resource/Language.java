package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * Represents a language.
 */
public class Language extends AbstractResource {
  /**
   * The unique identifier of the language
   */
  private final Integer id;

  /**
   * The name of the language
   */
  private final String name;

  /**
   * Creates a language with an associated id.
   * 
   * @param id the unique identifier.
   * @param name the name.
   */
  public Language(Integer id, String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * Creates a language.
   * 
   * @param name the name.
   */
  public Language(String name) {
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
