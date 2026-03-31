package it.unipd.dei.webapp.resource;

/**
 * Central dictionary for all application actions
 */
public final class Actions {
  /**
   * The creation of an age rating
   */
  public static final String CREATE_AGE_RATING = "CREATE_AGE_RATING";

  /**
   * This class can be neither instantiated nor sub-classed.
   */
  private Actions() {
    throw new AssertionError(String.format("No instances of %s allowed.", Actions.class.getName()));
  }
}
