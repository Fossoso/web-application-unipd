package it.unipd.dei.webapp.resource;

import java.io.Serial;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class AppUser implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private int role;
    private Timestamp created;
    private Timestamp lastUpdate;
    private boolean isActive;

    public AppUser(int id, String username, String password, String email, String firstName, String lastName, int role, Timestamp created, Timestamp lastUpdate, boolean isActive) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.created = created;
        this.lastUpdate = lastUpdate;
        this.isActive = isActive;
    }

    public AppUser() {
    }

    public AppUser(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public static AppUser fromDBRow(ResultSet rs) throws SQLException {
        return new UserBuilder().id(rs.getInt("id")).username(rs.getString("username")).email(rs.getString("email")).password(rs.getString("password")).firstName(rs.getString("first_name")).lastName(rs.getString("last_name")).role(rs.getInt("role")).created(rs.getTimestamp("created")).lastUpdate(rs.getTimestamp("last_update")).isActive(rs.getBoolean("isActive")).build();
    }

    @Override
    public String toString() {
        return "AppUser{" + "id=" + id + ", username='" + username + '\'' + ", password='" + (password != null ? "****" : "null") + '\'' + ", email='" + email + '\'' + ", firstName='" + firstName + '\'' + ", lastName='" + lastName + '\'' + ", role=" + role + ", created=" + created + ", lastUpdate=" + lastUpdate + ", isActive=" + isActive + '}';
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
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

    public int getRole() {
        return role;
    }

    public Timestamp getCreated() {
        return created;
    }

    public Timestamp getLastUpdate() {
        return lastUpdate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void resetPassword() {
        this.password = null;
    }

    public static class UserBuilder {
        private int id;
        private String username;
        private String password;
        private String email;
        private String firstName;
        private String lastName;
        private int role;
        private Timestamp created;
        private Timestamp lastUpdate;
        private boolean isActive;

        public UserBuilder() {
        }

        public UserBuilder id(int id) {
            this.id = id;
            return this;
        }

        public UserBuilder username(String username) {
            this.username = username;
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

        public UserBuilder role(int role) {
            this.role = role;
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

        public UserBuilder isActive(boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public AppUser build() {
            return new AppUser(id, username, password, email, firstName, lastName, role, created, lastUpdate, isActive);
        }
    }
}
