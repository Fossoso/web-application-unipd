package it.unipd.dei.webapp.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO responsible for calculating the maximum available
 * refund amount for every rental associated with a specific user.
 * * It returns a Map where the key is the rent ID and the value is the double
 * representing the remaining money that can be refunded.
 */
public final class GetRefundableAmountsByUserDAO extends AbstractDAO<Map<Integer, Double>> {

    /**
     * The SQL query calculates the maximum refundable amount dynamically,
     * computing maxRefundable = (rent + extensions) - refunds.
     */
    private static final String STATEMENT =
            "SELECT r.id AS rent_id, " +
                    "       COALESCE(SUM(CASE WHEN t.type IN ('rent', 'extension') THEN t.amount ELSE 0 END), 0) - " +
                    "       COALESCE(SUM(CASE WHEN t.type = 'refund' THEN t.amount ELSE 0 END), 0) AS max_refundable " +
                    "FROM Rent r " +
                    "LEFT JOIN Transactions t ON r.id = t.rent " +
                    "WHERE r.user_id = ? " +
                    "GROUP BY r.id";

    private final int userId;

    /**
     * @param conn   the connection to the database.
     * @param userId the ID of the user whose rentals we are checking.
     */
    public GetRefundableAmountsByUserDAO(final Connection conn, final int userId) {
        super(conn);
        this.userId = userId;
    }

    /**
     * Executes the database query and processes the ResultSet.
     * * @throws Exception if a database error occurs during execution.
     */
    @Override
    protected void doAccess() throws Exception {
        Map<Integer, Double> map = new HashMap<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {

            // bind the target user ID to the '?' in the SQL query
            pstmt.setInt(1, userId);

            // execute the query and process the results
            try (ResultSet rs = pstmt.executeQuery()) {

                // iterate through every rental returned by the database
                while (rs.next()) {
                    // extract the rent ID and the calculated mathematical result
                    int rentId = rs.getInt("rent_id");
                    double maxRefundable = rs.getDouble("max_refundable");

                    // store the result in the map
                    map.put(rentId, maxRefundable);
                }
            }
        }

        this.outputParam = map;
    }
}