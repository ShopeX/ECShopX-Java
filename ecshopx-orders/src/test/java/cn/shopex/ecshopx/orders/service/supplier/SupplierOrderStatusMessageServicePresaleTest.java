package cn.shopex.ecshopx.orders.service.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.orders.service.supplier.OrdersShopexErpSettingRedisReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SupplierOrderStatusMessageServicePresaleTest {

	private final SupplierOrderStatusMessageService service =
			new SupplierOrderStatusMessageService(new FixedErpReader(false));

	@Test
	void presaleDepositNotPayShowsWaitDeposit() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "NOTPAY");
		assertThat(service.getOrderStatusMsgForSupplier(row)).isEqualTo("待付定金");
	}

	@Test
	void presaleTailPhaseShowsWaitTail() {
		Map<String, Object> row = presaleRow("deposit", "NOTPAY", "TAIL_PAY");
		assertThat(service.getOrderStatusMsgForSupplier(row)).isEqualTo("待付尾款");
	}

	@Test
	void nonPresaleNotPayShowsWaitPay() {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", false);
		row.put("order_status", "NOTPAY");
		row.put("pay_status", "NOTPAY");
		assertThat(service.getOrderStatusMsgForSupplier(row)).isEqualTo("待支付");
	}

	private static Map<String, Object> presaleRow(String type, String orderStatus, String payStatus) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", type);
		row.put("order_status", orderStatus);
		row.put("pay_status", payStatus);
		row.put("cancel_status", "NO_APPLY_CANCEL");
		return row;
	}

	private static final class FixedErpReader extends OrdersShopexErpSettingRedisReader {
		private final boolean open;

		private FixedErpReader(boolean open) {
			super(null, new ObjectMapper());
			this.open = open;
		}

		@Override
		public boolean isErpOpen(long companyId) {
			return open;
		}
	}
}