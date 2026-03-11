package com.catalog.admin.dao;

import com.catalog.admin.model.Sku;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SkuDao {

    private static final Logger log = LoggerFactory.getLogger(SkuDao.class);

    private final MySQLPool pool;

    public SkuDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(Sku sku) {
        String sql = "INSERT INTO skus (product_id, sku_code, selling_price, status) VALUES (?, ?, ?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        sku.getProductId(),
                        sku.getSkuCode(),
                        sku.getSellingPrice(),
                        sku.getStatus()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<List<Sku>> findByProductId(Long productId) {
        String sql = "SELECT id, product_id, sku_code, selling_price, status, created_at, updated_at " +
                     "FROM skus WHERE product_id = ? ORDER BY id";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(productId))
                .map(this::mapRows);
    }

    public Future<Optional<Sku>> findById(Long id) {
        String sql = "SELECT id, product_id, sku_code, selling_price, status, created_at, updated_at " +
                     "FROM skus WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(this::mapSingle);
    }

    public Future<Boolean> existsBySkuCode(String skuCode) {
        String sql = "SELECT COUNT(*) AS cnt FROM skus WHERE sku_code = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuCode))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Boolean> existsBySkuCodeExcludingId(String skuCode, Long excludeId) {
        String sql = "SELECT COUNT(*) AS cnt FROM skus WHERE sku_code = ? AND id != ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuCode, excludeId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    public Future<Integer> update(Long id, Sku sku) {
        String sql = "UPDATE skus SET product_id = ?, sku_code = ?, selling_price = ?, status = ? WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(
                        sku.getProductId(),
                        sku.getSkuCode(),
                        sku.getSellingPrice(),
                        sku.getStatus(),
                        id))
                .map(RowSet::rowCount);
    }

    public Future<Integer> deleteById(Long id) {
        String sql = "DELETE FROM skus WHERE id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(id))
                .map(RowSet::rowCount);
    }

    private List<Sku> mapRows(RowSet<Row> rows) {
        List<Sku> list = new ArrayList<>();
        for (Row row : rows) {
            list.add(mapRow(row));
        }
        return list;
    }

    private Optional<Sku> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        return Optional.of(mapRow(rows.iterator().next()));
    }

    private Sku mapRow(Row row) {
        BigDecimal price = row.getNumeric("selling_price") != null
                ? row.getNumeric("selling_price").bigDecimalValue()
                : null;
        return Sku.builder()
                .id(row.getLong("id"))
                .productId(row.getLong("product_id"))
                .skuCode(row.getString("sku_code"))
                .sellingPrice(price)
                .status(row.getString("status"))
                .createdAt(row.getLocalDateTime("created_at"))
                .updatedAt(row.getLocalDateTime("updated_at"))
                .build();
    }
}
