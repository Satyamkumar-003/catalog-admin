package com.catalog.admin.dao;

import com.catalog.admin.model.User;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class UserDao {

    private static final Logger log = LoggerFactory.getLogger(UserDao.class);

    private final MySQLPool pool;

    public UserDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Optional<User>> findByUsername(String username) {
        String sql = "SELECT id, username, email, password_hash, active, created_at, updated_at " +
                     "FROM users WHERE username = ?";

        return pool.preparedQuery(sql)
                .execute(Tuple.of(username))
                .map(this::mapSingleUser);
    }

    public Future<Optional<User>> findById(Long id) {
        String sql = "SELECT id, username, email, password_hash, active, created_at, updated_at " +
                     "FROM users WHERE id = ?";

        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingleUser);
    }

    public Future<Boolean> existsByUsername(String username) {
        String sql = "SELECT COUNT(*) as cnt FROM users WHERE username = ?";

        return pool.preparedQuery(sql)
                .execute(Tuple.of(username))
                .map(rows -> {
                    Row row = rows.iterator().next();
                    return row.getLong("cnt") > 0;
                });
    }

    private Optional<User> mapSingleUser(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        Row row = rows.iterator().next();
        return Optional.of(mapRowToUser(row));
    }

    private User mapRowToUser(Row row) {
        return User.builder()
                .id(row.getLong("id"))
                .username(row.getString("username"))
                .email(row.getString("email"))
                .passwordHash(row.getString("password_hash"))
                .active(row.getBoolean("active"))
                .createdAt(row.getLocalDateTime("created_at"))
                .updatedAt(row.getLocalDateTime("updated_at"))
                .build();
    }
}
