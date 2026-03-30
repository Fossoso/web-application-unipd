package it.unipd.dei.webapp.resource;

public class RatingPG {
  private final String name;
  private final String description;

  public RatingPG(String name, String description) {
    this.name = name;
    this.description = description;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }
}
