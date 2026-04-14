package it.unipd.dei.webapp.resource;

import java.sql.Timestamp;
/**
 * Represents a rent for the application.
 *
 */
public class Rent {
    /**
     * The ID of the rent.
     */
    private final int id;
    /**
     * The ID of the movie.
     */
    private final int movieId;
    /**
     * The title of the movie.
     */
    private final String movieTitle;
    /**
     * The date of the purchase.
     */
    private final Timestamp checkout;
    /**
     * The status of the movie.
     */
    private final boolean isActive;
    /**
     * The date of the expiration of the rent.
     */
    private final Timestamp expiration;


    /**
     * Creates a new rent.
     *
     * @param id         the ID of the rent.
     * @param movieId    the id of the movie.
     * @param movieTitle      the title of the movie.
     * @param checkout  the date of the purchase.
     * @param isActive   the status of the movie.
     * @param expiration   the date of the expiration of the rent.
     */

    public Rent(int id, int movieId, String movieTitle, Timestamp checkout, boolean isActive, Timestamp expiration) {
        this.id = id;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.checkout = checkout;
        this.isActive = isActive;
        this.expiration = expiration;
    }

    /**
     * Returns the ID of the rent.
     *
     * @return the ID of the rent.
     */
    public int getId() { return id; }
    /**
     * Returns the ID of the movie.
     *
     * @return the ID of the movie.
     */
    public int getMovieId() { return movieId; }
    /**
     * Returns the movie title.
     *
     * @return the movie title.
     */
    public String getMovieTitle() { return movieTitle; }
    /**
     * Returns the date of the purchase.
     *
     * @return the date of the purchase.
     */
    public Timestamp getCheckout() { return checkout; }
    /**
     * Returns the status of the movie.
     *
     * @return the status of the movie.
     */
    public boolean isActive() { return isActive; }
    /**
     * Returns the date of the expiration of the rent.
     *
     * @return the date of the expiration of the rent
     */
    public Timestamp getExpiration() { return expiration; }
}