package cn.shopex.ecshopx.migration;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OrderResourceFreezeMigrationSqlTest {
	@Test
	void migrationAddsFrozenAndLockColumns() throws Exception {
		String sql = Files.readString(Path.of("src/main/resources/db/migration/V00000000000015.sql"));
		assertTrue(sql.contains("store_frozen"));
		assertTrue(sql.contains("presale_stock_frozen"));
		assertTrue(sql.contains("activity_store_frozen"));
		assertTrue(sql.contains("lock_order_id"));
		assertTrue(sql.contains("frozen_point"));
		assertTrue(sql.contains("reserve_status"));
		assertTrue(sql.contains("promotions_limit_person"));
		assertTrue(sql.contains("distribution_distributor_items"));
		assertTrue(sql.contains("promotion_groups_rel_goods"));
	}
}