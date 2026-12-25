package cn.shopex.ecshopx.migration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OrderAuditStatusBackfillMigrationSqlTest {
	@Test
	void backfillApprovesPaidNonCrossBorderOrders() throws Exception {
		String sql = Files.readString(Path.of("src/main/resources/db/migration/V00000000000017.sql"));
		assertTrue(sql.contains("orders_normal_orders"));
		assertTrue(sql.contains("audit_status"));
		assertTrue(sql.contains("approved"));
		assertTrue(sql.contains("PAYED"));
		assertTrue(sql.contains("`type` <> 1"));
		assertFalse(sql.contains("WHERE `type` = 1"));
	}
}