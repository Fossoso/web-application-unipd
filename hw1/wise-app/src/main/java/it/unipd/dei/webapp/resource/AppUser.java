package it.unipd.dei.webapp.resource;

import java.io.Serial;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Represents a user of the application.
 *
 * @author Filippo Tiberio
 * @version 1.00
 * @since 1.00
 */
public class AppUser extends AbstractResource implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int id;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole userRole;
    private Timestamp created;
    private Timestamp lastUpdate;
    private boolean active;

    public AppUser(int id, String password, String email, String firstName, String lastName, UserRole userRole, Timestamp created, Timestamp lastUpdate, boolean active) {
        this.id = id;
        this.password = password;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userRole = userRole;
        this.created = created;
        this.lastUpdate = lastUpdate;
        this.active = active;
    }

    public AppUser() {
    }

    public AppUser(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public static AppUser fromDBRow(ResultSet rs) throws SQLException {

        UserRole userRole = new UserRole.RoleBuilder()
                .id(rs.getInt("role"))
                .description(rs.getString("description"))
                .build();

        return new UserBuilder()
                .id(rs.getInt("id"))
                .email(rs.getString("email"))
                .password(rs.getString("password"))
                .firstName(rs.getString("first_name"))
                .lastName(rs.getString("last_name"))
                .role(userRole)
                .created(rs.getTimestamp("created"))
                .lastUpdate(rs.getTimestamp("last_update"))
                .isActive(rs.getBoolean("is_active")).build();
    }

    @Override
    public String toString() {
        return "AppUser{" + "id=" + id +  ", password='" + (password != null ? "****" : "null") + '\'' + ", email='" + email + '\'' + ", firstName='" + firstName + '\'' + ", lastName='" + lastName + '\'' + ", role=" + userRole + ", created=" + created + ", lastUpdate=" + lastUpdate + ", active=" + active + '}';
    }

    public int getId() {
        return id;
    }
    public String getPassword() {
        return password;
    }
    public String getEmail() {
        return email;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public UserRole getUserRole() {
        return userRole;
    }
    public Timestamp getCreated() {
        return created;
    }
    public Timestamp getLastUpdate() {
        return lastUpdate;
    }
    public boolean isActive() {
        return active;
    }
    public void resetPassword() {
        this.password = null;
    }

//    @Override
//    public void writeJSON(JsonGenerator jg) throws Exception {
//        jg.writeStartObject();
//        jg.writeNumberField("id", id);
//        jg.writeStringField("email", email);
//        jg.writeStringField("firstName", firstName);
//        jg.writeStringField("lastName", lastName);
//        if (userRole != null) {
//            jg.writeFieldName("userRole");
//            userRole.writeJSON(jg);
//        }
//        if (created != null) {
//            jg.writeStringField("created", created.toString());
//        }
//        if (lastUpdate != null) {
//            jg.writeStringField("lastUpdate", lastUpdate.toString());
//        }
//        jg.writeBooleanField("is_active", active);
//        jg.writeEndObject();
//    }

    public static class UserBuilder {
        private int id;
        private String password;
        private String email;
        private String firstName;
        private String lastName;
        private UserRole userRole;
        private Timestamp created;
        private Timestamp lastUpdate;
        private boolean active;

        public UserBuilder() {
        }

        public UserBuilder id(int id) {
            this.id = id;
            return this;
        }

        public UserBuilder password(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserBuilder role(UserRole userRole) {
            this.userRole = userRole;
            return this;
        }

        public UserBuilder created(Timestamp created) {
            this.created = created;
            return this;
        }

        public UserBuilder lastUpdate(Timestamp lastUpdate) {
            this.lastUpdate = lastUpdate;
            return this;
        }

        public UserBuilder isActive(boolean active) {
            this.active = active;
            return this;
        }

        public AppUser build() {
            return new AppUser(id,  password, email, firstName, lastName, userRole, created, lastUpdate, active);
        }
    }
}
