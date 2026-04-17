package it.unipd.dei.webapp.database.rentals;

import it.unipd.dei.webapp.database.AbstractDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public final class InsertRentExpirationDAO extends AbstractDAO<Integer> {

    private static final String STATEMENT =
            "INSERT INTO rent_expiration (rent, expiration, created) VALUES (?, ?, ?) RETURNING id";

    private final int rentId;
    private final int days;

    public InsertRentExpirationDAO(final Connection con, final int rentId, final int days) {
        super(con);
        this.rentId = rentId;
        this.days = days;
    }

    @Override
    protected void doAccess() throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Timestamp expiration = new Timestamp(now.getTime() + (long) days * 24 * 60 * 60 * 1000);

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, rentId);
            pstmt.setTimestamp(2, expiration);
            pstmt.setTimestamp(3, now);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                this.outputParam = rs.getInt("id");
            }


            //pstmt.executeUpdate();
        }

        LOGGER.info("Rent expiration inserted for rent %d, expires in %d days.", rentId, days);
    }
}