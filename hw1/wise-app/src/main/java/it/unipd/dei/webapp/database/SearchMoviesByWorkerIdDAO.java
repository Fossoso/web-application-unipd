package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.resource.AgeRating;
import it.unipd.dei.webapp.resource.Movie;

/**
 * Retrieves the profile information of a worker (name and surname) and
 * searches for all movies in which they participated.
 * <p>
 * This DAO executes two separate queries to ensure the worker's data is retrieved
 * even if they currently have no associated movies in the database.
 * </p>
 */
public final class SearchMoviesByWorkerIdDAO extends AbstractDAO<List<Movie>> {

    /**
     * The SQL statement to retrieve the worker's personal information.
     */
    private static final String STATEMENT_WORKER =
            "SELECT name, surname FROM Worker WHERE worker_id = ?";

    /**
     * The SQL statement to retrieve the movies.
     * Joins Movie with Credit to filter by worker_id and joins with AgeRating for complete movie data.
     */
    private static final String STATEMENT_MOVIES =
            "SELECT DISTINCT m.*, ar.name AS rating_name, ar.description AS rating_description " +
                    "FROM Movie AS m " +
                    "INNER JOIN Credit AS c ON m.movie_id = c.movie_id " +
                    "INNER JOIN AgeRating AS ar ON m.rating = ar.rating_id " +
                    "WHERE c.worker_id = ?";

    /**
     * The unique identifier of the worker.
     */
    private final Integer workerId;

    /**
     * The retrieved first name of the worker.
     */
    private String workerName;

    /**
     * The retrieved surname of the worker.
     */
    private String workerSurname;

    /**
     * Creates a new object to search for a worker's info and their associated movies.
     * * @param con the database connection.
     * @param workerId the ID of the worker.
     */
    public SearchMoviesByWorkerIdDAO(final Connection con, final Integer workerId) {
        super(con);
        this.workerId = workerId;
    }

    @Override
    protected final void doAccess() throws SQLException {

        PreparedStatement pstmtWorker = null;
        ResultSet rsWorker = null;

        PreparedStatement pstmtMovies = null;
        ResultSet rsMovies = null;

        // Results of the search
        final List<Movie> movies = new ArrayList<>();

        try {
            // --- 1. Fetch the Worker's Name and Surname ---
            pstmtWorker = con.prepareStatement(STATEMENT_WORKER);
            pstmtWorker.setInt(1, workerId);
            rsWorker = pstmtWorker.executeQuery();

            if (rsWorker.next()) {
                this.workerName = rsWorker.getString("name");
                this.workerSurname = rsWorker.getString("surname");
            } else {
                LOGGER.warn("Worker with ID {} not found in the database.", workerId);
                // If no worker is found, fields remain null
            }

            // --- 2. Fetch the Movies ---
            pstmtMovies = con.prepareStatement(STATEMENT_MOVIES);
            pstmtMovies.setInt(1, workerId);
            rsMovies = pstmtMovies.executeQuery();

            while (rsMovies.next()) {
                // Instantiate a new movie object using the builder pattern
                Movie movie = Movie.builder()
                        .withId(rsMovies.getInt("movie_id"))
                        .withTitle(rsMovies.getString("title"))
                        .withSynopsis(rsMovies.getString("synopsis"))
                        .withReleaseYear(rsMovies.getInt("release_year"))
                        .withRunningTime(rsMovies.getInt("running_time"))
                        .withAgeRating(new AgeRating(rsMovies.getString("rating_name"), rsMovies.getString("rating_description")))
                        .withBasePriceEur(rsMovies.getDouble("base_price_eur"))
                        .withPosterPic(rsMovies.getString("poster_pic"))
                        .withTrailer(rsMovies.getString("trailer"))
                        .build();

                movies.add(movie);
            }

            LOGGER.info("Successfully retrieved profile info and %d movies for worker with ID %d", movies.size(), workerId);

        } finally {
            // Safely close all database resources in reverse order of their opening
            if (rsWorker != null) {
                rsWorker.close();
            }
            if (pstmtWorker != null) {
                pstmtWorker.close();
            }
            if (rsMovies != null) {
                rsMovies.close();
            }
            if (pstmtMovies != null) {
                pstmtMovies.close();
            }
        }

        // Sets the output parameter that can be retrieved by getOutputParam()
        this.outputParam = movies;
    }

    /**
     * Gets the first name of the retrieved worker.
     * * @return the worker's name, or null if the worker was not found.
     */
    public String getWorkerName() {
        return workerName;
    }

    /**
     * Gets the surname of the retrieved worker.
     * * @return the worker's surname, or null if the worker was not found.
     */
    public String getWorkerSurname() {
        return workerSurname;
    }
}