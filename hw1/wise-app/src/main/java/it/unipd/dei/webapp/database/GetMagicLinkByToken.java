package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.MagicLink;

import java.sql.*;

public class GetMagicLinkByToken extends AbstractDAO<MagicLink> {
    private static final String STATEMENT = "SELECT * FROM magiclinks WHERE token = ?";

    private final String token;

    public GetMagicLinkByToken(final Connection con, String token) {
        super(con);

        if (token == null) {
            LOGGER.error("The token cannot be null!");
            throw new NullPointerException("The token cannot be null!");
        }

        this.token = token;
    }

    @Override
    protected void doAccess() throws Exception {
        MagicLink returning = null;

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, token);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    returning = MagicLink.fromDBRow(rs);
                }
            }

            this.outputParam = returning;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                this.outputParam = null;
            } else {
                throw e;
            }
        }
    }
}
