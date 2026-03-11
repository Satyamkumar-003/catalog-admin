package com.catalog.admin.dao;

import com.catalog.admin.model.ProductVersion;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class ProductVersionDao {

    private static final Logger log = LoggerFactory.getLogger(ProductVersionDao.class);

    private final MySQLPool pool;

    public ProductVersionDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(ProductVersion version) {
        String sql = "INSERT INTO product_versions (product_id, old_data, changed_by) VALUES (?, CAST(? AS JSON), ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        version.getProductId(),
                        version.getOldData(),
                        version.getChangedBy()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<ProductVersion>> findByProductId(Long productId) {
        String sql = "SELECT id, product_id, old_data, changed_by, changed_at " +
                     "FROM product_versions WHERE product_id = ? ORDER BY changed_at DESC";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(productId))
                .map(this::mapRows);
    }

    private List<ProductVersion> mapRows(RowSet<Row> rows) {
        List<ProductVersion> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private ProductVersion mapRow(Row row) {
        return ProductVersion.builder()
                .id(row.getLong("id"))
                .productId(row.getLong("product_id"))
                .oldData(row.getString("old_data"))
                .changedBy(row.getLong("changed_by"))
                .changedAt(row.getLocalDateTime("changed_at"))
                .build();
    }
}
