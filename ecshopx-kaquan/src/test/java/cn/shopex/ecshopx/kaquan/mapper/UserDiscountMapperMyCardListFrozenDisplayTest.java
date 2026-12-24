package cn.shopex.ecshopx.kaquan.mapper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserDiscountMapperMyCardListFrozenDisplayTest {

	@Test
	@DisplayName("我的卡券未使用页排除已冻结券")
	void unusedTabExcludesFrozenCoupons() throws Exception {
		String tab1 = tabBranch("TAB1");
		assertTrue(tab1.contains("lock_order_id"), tab1);
		assertTrue(tab1.contains("= 0") || tab1.contains("=0"), tab1);
	}

	@Test
	@DisplayName("我的卡券未使用页保留 PAYING 快照冻结券")
	void unusedTabKeepsPayingSnapshotFrozenCoupons() throws Exception {
		String tab1 = tabBranch("TAB1");
		assertTrue(tab1.contains("snapshotLockOrderIds"), tab1);
		assertTrue(tab1.contains("lock_order_id IN") || tab1.contains("lock_order_id IN"), tab1);
	}

	@Test
	@DisplayName("我的卡券已使用页包含已冻结券")
	void usedTabIncludesFrozenCoupons() throws Exception {
		String tab2 = tabBranch("TAB2");
		assertTrue(tab2.contains("status = 2") || tab2.contains("status=2"), tab2);
		assertTrue(tab2.contains("lock_order_id"), tab2);
	}

	@Test
	@DisplayName("我的卡券已使用页排除 PAYING 快照冻结券")
	void usedTabExcludesPayingSnapshotFrozenCoupons() throws Exception {
		String tab2 = tabBranch("TAB2");
		assertTrue(tab2.contains("snapshotLockOrderIds"), tab2);
		assertTrue(tab2.contains("NOT IN"), tab2);
	}

	@Test
	@DisplayName("我的卡券过期页不把冻结券当过期未使用")
	void expiredTabExcludesFrozenCoupons() throws Exception {
		String tab3 = tabBranch("TAB3");
		assertTrue(tab3.contains("lock_order_id"), tab3);
		assertFalse(tab3.contains("status = 2"), tab3);
	}

	@Test
	@DisplayName("我的卡券过期页保留 PAYING 快照冻结券")
	void expiredTabKeepsPayingSnapshotFrozenCoupons() throws Exception {
		String tab3 = tabBranch("TAB3");
		assertTrue(tab3.contains("snapshotLockOrderIds"), tab3);
	}

	private static String tabBranch(String mode) throws Exception {
		String xml = Files.readString(Path.of("src/main/resources/mapper/UserDiscountMapper.xml"));
		String where = fragment(xml, "MyUserCardListWhere");
		String marker = "f.statusFilterMode == \"" + mode + "\"";
		int start = where.indexOf(marker);
		int end = where.indexOf("</when>", start);
		return where.substring(start, end);
	}

	private static String fragment(String xml, String id) {
		String open = "<sql id=\"" + id + "\">";
		int start = xml.indexOf(open);
		int end = xml.indexOf("</sql>", start);
		return xml.substring(start, end);
	}
}
