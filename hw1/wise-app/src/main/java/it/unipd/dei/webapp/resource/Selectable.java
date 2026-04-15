package it.unipd.dei.webapp.resource;

/**
 * An abstract resource that adds a selection state.
 */
public class Selectable extends AbstractResource {

    /**
     * The selection state of the resource.
     */
    protected final Boolean isSelected;

    /**
     * Initializes the selectable resource.
     * @param selected the selection state.
     */
    public Selectable(final Boolean isSelected) {
      this.isSelected = isSelected;
    }

    /**
     * Checks if the resource is selected.
     * @return {@code true} if selected, {@code false} otherwise.
     */
    public final Boolean getSelected() {
      return isSelected;
    }
}
