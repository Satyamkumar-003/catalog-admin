package com.catalog.admin.dao;

import com.catalog.admin.model.SkuInventory;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class SkuInventoryDao {

    private static final Logger log = LoggerFactory.getLogger(SkuInventoryDao.class);

    private final MySQLPool pool;

    public SkuInventoryDao(MySQLPool pool) {
        this.pool = pool;
    }

    public Future<Long> insert(SkuInventory inventory) {
        String sql = "INSERT INTO sku_inventory (sku_id, quantity) VALUES (?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(inventory.getSkuId(), inventory.getQuantity()))
                .map(rows -> rows.property(MySQLClient.LAST_INSERTED_ID));
    }

    public Future<Optional<SkuInventory>> findBySkuId(Long skuId) {
        String sql = "SELECT id, sku_id, quantity, last_updated FROM sku_inventory WHERE sku_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuId))
                .map(this::mapSingle);
    }

    public Future<Integer> updateQuantity(Long skuId, int quantity) {
        String sql = "UPDATE sku_inventory SET quantity = ? WHERE sku_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(quantity, skuId))
                .map(RowSet::rowCount);
    }

    /**
     * Upserts the inventory row: inserts if absent, updates quantity if present.
     */
    public Future<Void> upsert(Long skuId, int quantity) {
        String sql = "INSERT INTO sku_inventory (sku_id, quantity) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuId, quantity))
                .mapEmpty();
    }

    private Optional<SkuInventory> mapSingle(RowSet<Row> rows) {
        if (rows.size() == 0) {
            return Optional.empty();
        }
        Row row = rows.iterator().next();
        return Optional.of(SkuInventory.builder()
                .id(row.getLong("id"))
                .skuId(row.getLong("sku_id"))
                .quantity(row.getInteger("quantity"))
                .lastUpdated(row.getLocalDateTime("last_updated"))
                .build());
    }
}
