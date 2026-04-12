package it.unipd.dei.webapp.resource;

import java.io.Serial;
import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Represents a magic link for passwordless login.
 *
 * @author Filippo Tiberio
 * @version 1.00
 * @since 1.00
 */
public class MagicLink extends AbstractResource implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;


    private int id;
    private int user_id;
    private String token;
    private Timestamp created;
    private Timestamp exp;

    public MagicLink(int id, int user_id, String token, Timestamp created, Timestamp exp) {
        this.id = id;
        this.user_id = user_id;
        this.token = token;
        this.created = created;
        this.exp = exp;
    }

    public MagicLink() {
    }

    private MagicLink(Builder builder) {
        this.id = builder.id;
        this.user_id = builder.user_id;
        this.token = builder.token;
        this.created = builder.created;
        this.exp = builder.exp;
    }

    public int getId() {
        return id;
    }

    public int getUser_id() {
        return user_id;
    }

    public String getToken() {
        return token;
    }

    public Timestamp getCreated() {
        return created;
    }

    public Timestamp getExp() {
        return exp;
    }


    public static MagicLink fromDBRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int user_id = rs.getInt("user_id");
        String token = rs.getString("token");
        Timestamp created = rs.getTimestamp("created");
        Timestamp exp = rs.getTimestamp("exp");

        return new MagicLink(id, user_id, token, created, exp);
    }

    public static class Builder {
        private int id;
        private int user_id;
        private String token;
        private Timestamp created;
        private Timestamp exp;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder user_id(int user_id) {
            this.user_id = user_id;
            return this;
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder created(Timestamp created) {
            this.created = created;
            return this;
        }

        public Builder exp(Timestamp exp) {
            this.exp = exp;
            return this;
        }

        public MagicLink build() {
            return new MagicLink(this);
        }
    }


}