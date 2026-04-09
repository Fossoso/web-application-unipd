package it.unipd.dei.webapp.resource;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * Represents a movie credit.
 */
public class Credit extends AbstractResource{
  /**
   * The accredited  worker
   */
  private final Worker worker;

  /**
   * The role for which the worker is accredited
   */
  private final MovieRole role;

  /**
   * Creates a credit.
   * 
   * @param worker the worker.
   * @param role the role.
   */
  public Credit(Worker worker, MovieRole role) {
    this.worker = worker;
    this.role = role;
  }

  /**
   * Returns the worker.
   * 
   * @return the worker.
   */
  public Worker getWorker() {
    return worker;
  }

  /**
   * Returns the role.
   * 
   * @return the role.
   */
  public MovieRole getRole() {
    return role;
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
//
//    // Handling Worker
//    jg.writeFieldName("worker");
//    jg.writeFieldName("worker");
//    worker.writeJSON(jg);
//
//    // Handling Role
//    jg.writeFieldName("role");
//    role.writeJSON(jg);
//
//    jg.writeEndObject();
//  }
}
