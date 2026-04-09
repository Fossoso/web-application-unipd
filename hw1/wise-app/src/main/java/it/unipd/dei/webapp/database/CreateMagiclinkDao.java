package it.unipd.dei.webapp.database;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.sql.Timestamp;

import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.utils.TokenGenerator;

import java.sql.*;

public class CreateMagiclinkDao extends AbstractDAO<String> {
    private static final String STATEMENT = "INSERT INTO magiclinks (user_id, token, created, exp) VALUES (?, ?, ?, ?) RETURNING *";

    private final Integer userid;

    public CreateMagiclinkDao(final Connection con, Integer userid) {
        super(con);

        if (userid == null) {
            LOGGER.error("The new user cannot be null!");
            throw new NullPointerException("The new user cannot be null!");
        }

        this.userid = userid;
    }

    @Override
    protected void doAccess() throws Exception {
        String token = TokenGenerator.generateToken();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setInt(1, userid);
            pstmt.setString(2, token);
            pstmt.setTimestamp(3, Timestamp.from(Instant.now()));
            pstmt.setTimestamp(4, Timestamp.from(Instant.now().plus(20, ChronoUnit.MINUTES)));
            pstmt.executeQuery();

            this.outputParam = token;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
//                LOGGER.warn("An account with email %s is already registered.", newUser.getEmail());
//                this.duplicateEmail = true;
                this.outputParam = null;
            } else {
                throw e;
            }
        }
    }
}
