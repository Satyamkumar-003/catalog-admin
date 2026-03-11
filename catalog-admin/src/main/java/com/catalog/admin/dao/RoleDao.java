package com.catalog.admin.dao;

import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class RoleDao {

    private static final Logger log = LoggerFactory.getLogger(RoleDao.class);

    private final MySQLPool pool;

    public RoleDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<List<String>> findRolesByUserId(Long userId) {
        String sql = "SELECT r.name FROM roles r " +
                     "INNER JOIN user_roles ur ON r.id = ur.role_id " +
                     "WHERE ur.user_id = ?";

        return pool.preparedQuery(sql)
                .execute(Tuple.of(userId))
                .map(rows -> {
                    List<String> roles = new ArrayList<>();
                    for (Row row : rows) {
                        roles.add(row.getString("name"));
                    }
                    return roles;
                });
    }
}
