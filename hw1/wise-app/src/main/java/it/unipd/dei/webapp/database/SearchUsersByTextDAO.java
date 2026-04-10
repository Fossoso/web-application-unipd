package it.unipd.dei.webapp.database;

import it.unipd.dei.webapp.resource.AppUser;
import it.unipd.dei.webapp.resource.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * XXX
 */
public final class SearchUsersByTextDAO extends AbstractDAO<List<AppUser>> {

    //    private static final String QUERY = "SELECT u.*, r.description " + "FROM appuser u " + "JOIN userrole r ON u.role = r.id " + "WHERE u.id = ? OR u.email ILIKE ? OR u.first_name ILIKE ? OR u.last_name ILIKE ? OR r.description ILIKE ?";
    private static final String QUERY = "SELECT u.*, r.description " + "FROM appuser u " + "JOIN userrole r ON u.role = r.id " + "WHERE  u.email ILIKE ? OR u.first_name ILIKE ? OR u.last_name ILIKE ? OR r.description ILIKE ?";


    private final String searchTerms;

    public SearchUsersByTextDAO(final Connection con, final String searchTerms) {
        super(con);
        this.searchTerms = (searchTerms == null) ? "" : "%" + searchTerms + "%";
    }

    @Override
    protected final void doAccess() throws SQLException {
        final List<AppUser> resultList = new ArrayList<>();

        try (PreparedStatement pstmt = con.prepareStatement(QUERY)) {
//            pstmt.setInt(1, Integer.parseInt(searchTerms.replaceAll("%", "")));
            pstmt.setString(1, searchTerms);
            pstmt.setString(2, searchTerms);
            pstmt.setString(3, searchTerms);
            pstmt.setString(4, searchTerms);
//            pstmt.setString(5, searchTerms);

            // Execute the query
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    resultList.add(AppUser.fromDBRow(rs));
                }
            }
        }
        this.outputParam = resultList;
    }
}
