package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.AppUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetAllProfilesDAO extends AbstractDAO<List<AppUser>> {

    private static final String STATEMENT =
            "SELECT a.*, r.description FROM appuser a " +
                    "LEFT JOIN userrole r ON a.role = r.id " +
                    "ORDER BY a.id";

    public GetAllProfilesDAO(final Connection con) {
        super(con);
    }

    @Override
    protected void doAccess() throws Exception {
        List<AppUser> users = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(STATEMENT);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                AppUser user = AppUser.fromDBRow(rs);
                user.resetPassword(); // do not show the password
                users.add(user);
            }
        }

        LOGGER.info("Loaded %d users.", users.size());
        this.outputParam = users;
    }
}