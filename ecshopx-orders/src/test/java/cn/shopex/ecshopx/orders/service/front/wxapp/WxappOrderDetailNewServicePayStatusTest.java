package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WxappOrderDetailNewServicePayStatusTest {

	@Test
	void presaleDepositPaidIsNotReportedAsPaid() {
		Map<String, Object> orderInfo = presale("ADVANCE_PAY");
		Map<String, Object> tradeInfo = new LinkedHashMap<>(Map.of("tradeState", "SUCCESS"));
		assertThat(WxappOrderDetailNewService.resolvePayStatus(orderInfo, tradeInfo)).isEqualTo("fail");
	}

	@Test
	void presaleTailPaidInFullIsSuccess() {
		Map<String, Object> orderInfo = presale("PAYED");
		assertThat(WxappOrderDetailNewService.resolvePayStatus(orderInfo, new LinkedHashMap<>()))
				.isEqualTo("success");
	}

	@Test
	void nonPresaleStillUsesTradeState() {
		Map<String, Object> orderInfo = new LinkedHashMap<>(Map.of("is_presale", false, "pay_status", "NOTPAY"));
		Map<String, Object> tradeInfo = new LinkedHashMap<>(Map.of("tradeState", "SUCCESS"));
		assertThat(WxappOrderDetailNewService.resolvePayStatus(orderInfo, tradeInfo)).isEqualTo("success");
		assertThat(WxappOrderDetailNewService.resolvePayStatus(orderInfo, new LinkedHashMap<>()))
				.isEqualTo("fail");
	}

	private static Map<String, Object> presale(String payStatus) {
		Map<String, Object> orderInfo = new LinkedHashMap<>();
		orderInfo.put("is_presale", true);
		orderInfo.put("pay_status", payStatus);
		return orderInfo;
	}
}
