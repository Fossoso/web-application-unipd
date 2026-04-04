package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.AppUser;

import java.sql.*;

public class RegisterDAO extends AbstractDAO<AppUser>{

    // TO DO: AGGIUNGERE NELL'INSERT IL RUOLO DELL'UTENTE QUANDO SARà RIEMPITA LA TABELLA USERROLE
    // Occhio che inserire nome e cognome è opzionale in fase di registrazione
    private static final String STATEMENT =
            "WITH new_user AS (" +
                    "    INSERT INTO appuser (email, password, first_name, last_name, created, last_update, role) " +
                    "    VALUES (?, ?, ?, ?, ?, ?, ?) " +
                    "    RETURNING *" +
                    ") " +
                    "SELECT u.*, r.description " +
                    "FROM new_user u " +
                    "LEFT JOIN userrole r ON u.role = r.id";


    private final AppUser newUser;
    private boolean duplicateEmail = false; // to save and return if the email is already register

    public boolean isDuplicateEmail() {
        return duplicateEmail;
    }

    public RegisterDAO(final Connection con, final AppUser newUser) {
        super(con);

        if (newUser == null) {
            LOGGER.error("The new user cannot be null!");
            throw new NullPointerException("The new user cannot be null!");
        }

        this.newUser = newUser;
    }

    @Override
    protected void doAccess() throws Exception {
        AppUser registeredUser = null;
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT)) {
            pstmt.setString(1, newUser.getEmail());
            pstmt.setString(2, newUser.getPassword());
            pstmt.setString(3, newUser.getFirstName());
            pstmt.setString(4, newUser.getLastName());
            pstmt.setTimestamp(5, now);  // created
            pstmt.setTimestamp(6, now);  // last_update
            pstmt.setInt(7, 0); //User role 0 -> Standard User

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    registeredUser = AppUser.fromDBRow(rs);
                    registeredUser.resetPassword();
                    LOGGER.info("User %s successfully registered!", registeredUser.getEmail());
                    this.outputParam = registeredUser;
                }
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                LOGGER.warn("An account with email %s is already registered.", newUser.getEmail());
                this.duplicateEmail = true;
                this.outputParam = null;
            } else {
                throw e;
            }
        }
    }
}
