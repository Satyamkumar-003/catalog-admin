package com.catalog.admin.dao;

import com.catalog.admin.model.Sku;
import io.vertx.core.Future;
import io.vertx.mysqlclient.MySQLPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SkuTagMappingDao {

    private static final Logger log = LoggerFactory.getLogger(SkuTagMappingDao.class);

    private final MySQLPool pool;

    public SkuTagMappingDao(MySQLPool pool) {
        this.pool = pool;
    }

    /**
     * Insert a mapping, ignoring if the pair already exists.
     */
    public Future<Void> insertIgnore(Long skuId, Long tagValueId) {
        String sql = "INSERT IGNORE INTO sku_tag_mapping (sku_id, tag_value_id) VALUES (?, ?)";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuId, tagValueId))
                .mapEmpty();
    }

    public Future<Boolean> exists(Long skuId, Long tagValueId) {
        String sql = "SELECT COUNT(*) AS cnt FROM sku_tag_mapping WHERE sku_id = ? AND tag_value_id = ?";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(skuId, tagValueId))
                .map(rows -> rows.iterator().next().getLong("cnt") > 0);
    }

    /**
     * Find all SKUs mapped to a given tag_value_id, returning full SKU rows.
     */
    public Future<List<Sku>> findSkusByTagValueId(Long tagValueId) {
        String sql = "SELECT s.id, s.product_id, s.sku_code, s.selling_price, " +
                     "s.status, s.created_at, s.updated_at " +
                     "FROM skus s " +
                     "INNER JOIN sku_tag_mapping m ON s.id = m.sku_id " +
                     "WHERE m.tag_value_id = ? " +
                     "ORDER BY s.id";
        return pool.preparedQuery(sql)
                .execute(Tuple.of(tagValueId))
                .map(this::mapSkuRows);
    }

    private List<Sku> mapSkuRows(RowSet<Row> rows) {
        List<Sku> list = new ArrayList<>();
        for (Row row : rows) {
            BigDecimal price = row.getNumeric("selling_price") != null
                    ? row.getNumeric("selling_price").bigDecimalValue()
                    : null;
            list.add(Sku.builder()
                    .id(row.getLong("id"))
                    .productId(row.getLong("product_id"))
                    .skuCode(row.getString("sku_code"))
                    .sellingPrice(price)
                    .status(row.getString("status"))
                    .createdAt(row.getLocalDateTime("created_at"))
                    .updatedAt(row.getLocalDateTime("updated_at"))
                    .build());
        }
        return list;
    }
}
