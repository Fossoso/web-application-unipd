package it.unipd.dei.webapp.resource;

import java.io.Serial;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Represents a user role in the application.
 *
 * @author Filippo Tiberio
 * @version 1.00
 * @since 1.00
 */
public class UserRole extends AbstractResource implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

//    private static final ObjectMapper MAPPER = new ObjectMapper();

    private int id;
    private String description;
    private Timestamp created;
    private Timestamp lastUpdate;
    private boolean active;

    public UserRole(int id, String description, Timestamp created, Timestamp lastUpdate, boolean active) {
        this.id = id;
        this.description = description;
        this.created = created;
        this.lastUpdate = lastUpdate;
        this.active = active;
    }

    public UserRole() {
    }

    public static UserRole fromDBRow(ResultSet rs) throws SQLException {
        return new RoleBuilder()
                .id(rs.getInt("id"))
                .description(rs.getString("description"))
                .created(rs.getTimestamp("created"))
                .lastUpdate(rs.getTimestamp("last_update"))
                .isActive(rs.getBoolean("is_active"))
                .build();
    }

    @Override
    public String toString() {
        return "Role{" + "id=" + id + ", description='" + description + '\'' + ", created=" + created + ", lastUpdate=" + lastUpdate + ", active=" + active + '}';
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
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

//    @Override
//    public void writeJSON(JsonGenerator jg) throws Exception {
//        MAPPER.writeValue(jg, this);
//    }

    public static class RoleBuilder {
        private int id;
        private String description;
        private Timestamp created;
        private Timestamp lastUpdate;
        private boolean active;

        public RoleBuilder() {
        }

        public RoleBuilder id(int id) {
            this.id = id;
            return this;
        }

        public RoleBuilder description(String description) {
            this.description = description;
            return this;
        }

        public RoleBuilder created(Timestamp created) {
            this.created = created;
            return this;
        }

        public RoleBuilder lastUpdate(Timestamp lastUpdate) {
            this.lastUpdate = lastUpdate;
            return this;
        }

        public RoleBuilder isActive(boolean active) {
            this.active = active;
            return this;
        }

        public UserRole build() {
            return new UserRole(id, description, created, lastUpdate, active);
        }
    }
}