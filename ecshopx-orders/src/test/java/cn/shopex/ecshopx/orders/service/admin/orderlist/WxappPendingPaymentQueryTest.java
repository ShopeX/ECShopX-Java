package cn.shopex.ecshopx.orders.service.admin.orderlist;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class WxappPendingPaymentQueryTest {
	// 14:32 UTC; exercise the actual bound MyBatis predicate against synthetic rows.
	private static final long NOW = 52320L;

	private static String predicate(Map<String, Object> filter) {
		var wrapper = new LambdaQueryWrapper<NormalOrders>();
		AdminOrderListQueryExecutor.applyNotpayAutoCancelConstraint(wrapper, filter);
		String sql = wrapper.getSqlSegment();
		for (var entry : wrapper.getParamNameValuePairs().entrySet()) {
			Object value = entry.getValue();
			sql = sql.replace("#{ew.paramNameValuePairs." + entry.getKey() + "}",
					value instanceof Number ? value.toString() : "'" + value + "'");
		}
		return sql;
	}

	@Test
	void adminNotpayDoesNotUseTailDeadline() {
		assertThat(predicate(Map.of("order_status", "NOTPAY")))
				.contains("auto_cancel_time").doesNotContain("tail_pay_deadline", "presale_snapshot");
	}

	// Run with ECX_TEST_MYSQL_SOCKET pointing at an isolated MySQL instance with a regression database.
	@Test
	@EnabledIfEnvironmentVariable(named = "ECX_TEST_MYSQL_SOCKET", matches = ".+")
	void sixTailOrdersHaveMatchingListAndCount() throws Exception {
		String where = "order_status='NOTPAY' AND " + predicate(Map.of(
				"order_status", "NOTPAY", "wxapp_pending_payment_at", NOW));
		String sql = """
				CREATE TEMPORARY TABLE orders_normal_orders(id INT, is_presale INT, order_status TEXT,
				 pay_status TEXT, cancel_status TEXT, pay_type TEXT, offline_payment_status INT,
				 auto_cancel_time TEXT, tail_pay_deadline INT, presale_snapshot TEXT);
				INSERT INTO orders_normal_orders VALUES
				 (1,1,'NOTPAY','ADVANCE_PAY','NO_APPLY_CANCEL','wxpay',-1,'52421',53000,NULL),
				 (2,1,'NOTPAY','ADVANCE_PAY','NO_APPLY_CANCEL','wxpay',-1,'52237',NULL,'{"tail_start":52800,"tail_end":54000}'),
				 (3,1,'NOTPAY','ADVANCE_PAY','NO_APPLY_CANCEL','point',-1,'52100',54000,NULL),
				 (4,1,'NOTPAY','TAIL_PAY','NO_APPLY_CANCEL','wxpay',-1,'52100',54000,NULL),
				 (5,1,'NOTPAY','TAIL_PAY','NO_APPLY_CANCEL','wxpay',-1,'52100',52320,NULL),
				 (6,1,'NOTPAY','ADVANCE_PAY','NO_APPLY_CANCEL','offline_pay',1,'52100',54000,NULL),
				 (7,1,'NOTPAY','TAIL_PAY','NO_APPLY_CANCEL','offline_pay',0,'54000',52319,NULL),
				 (8,1,'PAYED','PAYED','NO_APPLY_CANCEL','wxpay',-1,'54000',NULL,NULL),
				 (9,1,'CANCEL','ADVANCE_PAY','SUCCESS','wxpay',-1,'54000',54000,NULL),
				 (10,1,'NOTPAY','ADVANCE_PAY','REFUND_PROCESS','wxpay',-1,'54000',54000,NULL),
				 (11,0,'NOTPAY','NOTPAY','NO_APPLY_CANCEL','wxpay',-1,'52320',NULL,NULL),
				 (12,1,'NOTPAY','NOTPAY','NO_APPLY_CANCEL','wxpay',-1,'52320',54000,NULL);
				SELECT id FROM orders_normal_orders WHERE %s ORDER BY id;
				SELECT COUNT(*) FROM orders_normal_orders WHERE %s;
				""".formatted(where, where);
		Process p = new ProcessBuilder("mysql", "--no-defaults", "-uroot", "-NB",
				"--socket=" + System.getenv("ECX_TEST_MYSQL_SOCKET"), "regression").redirectErrorStream(true).start();
		try (var input = p.getOutputStream()) { input.write(sql.getBytes(StandardCharsets.UTF_8)); }
		String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		assertThat(p.waitFor()).as(output).isZero();
		assertThat(output.lines().toList()).containsExactly("1", "2", "3", "4", "5", "6", "6");
	}
}
