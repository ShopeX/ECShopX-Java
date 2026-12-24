package cn.shopex.ecshopx.kaquan.mapper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserDiscountMapperAvailableCouponFrozenFilterTest {

	@Test
	@DisplayName("可用券查询排除 lock_order_id 非 0 的冻结券")
	void availableCouponQueryExcludesFrozenLock() throws Exception {
		String xml = Files.readString(Path.of("src/main/resources/mapper/UserDiscountMapper.xml"));
		String where = fragment(xml, "NewUserCardListWhere");
		String available = otherwiseBranch(where);

		assertTrue(available.contains("lock_order_id"), available);
		assertTrue(
				available.contains("lock_order_id") && (available.contains("= 0") || available.contains("=0")),
				available);
	}

	@Test
	@DisplayName("本结算占用的冻结券仍出现在可用券查询中")
	void availableCouponQueryKeepsCouponLockedByCurrentCheckout() throws Exception {
		String xml = Files.readString(Path.of("src/main/resources/mapper/UserDiscountMapper.xml"));
		String where = fragment(xml, "NewUserCardListWhere");
		String available = otherwiseBranch(where);

		assertTrue(available.contains("checkoutLockOrderId"), available);
		assertTrue(available.contains("lock_order_id = #{f.checkoutLockOrderId}"), available);
	}

	@Test
	@DisplayName("不可用券查询仍按已核销或过期筛选")
	void invalidCouponQueryKeepsUsedOrExpiredRule() throws Exception {
		String xml = Files.readString(Path.of("src/main/resources/mapper/UserDiscountMapper.xml"));
		String where = fragment(xml, "NewUserCardListWhere");
		String invalid = whenBranch(where);

		assertTrue(invalid.contains("status = 2"), invalid);
		assertFalse(invalid.contains("lock_order_id"), invalid);
	}

	private static String fragment(String xml, String id) {
		String open = "<sql id=\"" + id + "\">";
		int start = xml.indexOf(open);
		int end = xml.indexOf("</sql>", start);
		return xml.substring(start, end);
	}

	private static String otherwiseBranch(String where) {
		int start = where.indexOf("<otherwise>");
		int end = where.indexOf("</otherwise>", start);
		return where.substring(start, end);
	}

	private static String whenBranch(String where) {
		int start = where.indexOf("<when test=\"f.validOnly != null and f.validOnly == false\">");
		int end = where.indexOf("</when>", start);
		return where.substring(start, end);
	}
}
