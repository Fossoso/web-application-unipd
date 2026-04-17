package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;
import it.unipd.dei.webapp.resource.rentals.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Searches for reantl in the database by a text query.
 */
public final class GetRentalsByTextDAO extends AbstractDAO<List<Rental>> {

    private final String query;
    private final boolean searchEmail;
    private final boolean searchTitle;

    public GetRentalsByTextDAO(final Connection con, String query, boolean searchEmail, boolean searchTitle) {
        super(con);
        this.query = (query == null || query.trim().isEmpty()) ? "%" : "%" + query + "%";
        this.searchEmail = searchEmail;
        this.searchTitle = searchTitle;
    }

    @Override
    protected void doAccess() throws Exception {
        List<Rental> rentals = new ArrayList<>();

        // Query
        StringBuilder sql = new StringBuilder(
                "SELECT r.id, r.user_id, a.email, a.first_name, a.last_name, r.movie_id, m.title, r.checkout " +
                        "FROM rent AS r " +
                        "JOIN movie AS m ON r.movie_id = m.movie_id " +
                        "JOIN appuser AS a ON a.id = r.user_id WHERE "
        );

        // dinamic logic for the 'where' filter
        if (searchEmail && searchTitle) {
            sql.append("(a.email ILIKE ? OR m.title ILIKE ?)");
        } else if (searchEmail) {
            sql.append("a.email ILIKE ?");
        } else if (searchTitle) {
            sql.append("m.title ILIKE ?");
        } else {
            sql.append("TRUE");
        }

        sql.append(" ORDER BY r.checkout DESC");

        try (PreparedStatement pstmt = con.prepareStatement(sql.toString())) {

            if (searchEmail && searchTitle) {
                pstmt.setString(1, query);
                pstmt.setString(2, query);
            } else {
                pstmt.setString(1, query);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rentals.add(new Rental(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("email"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getInt("movie_id"),
                            rs.getString("title"),
                            rs.getTimestamp("checkout"),
                            null
                    ));
                }
            }
        }
        this.outputParam = rentals;
    }
}