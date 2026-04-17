package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

public final class InsertTransactionDAO extends AbstractDAO<Void> {

    private static final String STATEMENT =
            "INSERT INTO transactions (rent, amount, type, created) VALUES (?, ?, ?::transaction_type, ?)";

    private final int rentId;
    private final double amount;
    private final String type;  // 'rent', 'extension', 'refund'

    public InsertTransactionDAO(final Connection conn, final int rentId, final double amount, final String type) {
        super(conn);
        this.rentId = rentId;
        this.amount = amount;
        this.type = type;
    }

    @Override
    protected void doAccess() throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, rentId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, type);
            pstmt.setTimestamp(4, now);

            pstmt.executeUpdate();
        }

        LOGGER.info("Transaction '%s' inserted for rent %d, amount %.2f.", type, rentId, amount);
    }
}