package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cn.shopex.ecshopx.common.exception.ResourceException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DiscountCardDoParamsServiceCashReduceValidationTest {

	@Mock
	private DiscountCardCodeUniquenessService codeUniquenessService;

	private DiscountCardDoParamsService service;

	@BeforeEach
	void setUp() {
		service = new DiscountCardDoParamsService(codeUniquenessService);
	}

	@Test
	void cashDecimalLeastCostGreaterThanReducePasses() {
		Map<String, Object> body = baseCashBody();
		body.put("least_cost", 1.5);
		body.put("reduce_cost", 1);

		assertThatCode(() -> service.apply(body, 38L)).doesNotThrowAnyException();
	}

	@Test
	void cashEqualTruncatedAmountsStillReject() {
		Map<String, Object> body = baseCashBody();
		body.put("least_cost", 1);
		body.put("reduce_cost", 1);

		assertThatThrownBy(() -> service.apply(body, 38L))
				.isInstanceOf(ResourceException.class)
				.hasMessage(KaquanDiscountCardMessages.CASH_REDUCE_MIN);
	}

	private static Map<String, Object> baseCashBody() {
		long now = System.currentTimeMillis() / 1000L;
		Map<String, Object> m = new HashMap<>();
		m.put("card_type", "cash");
		m.put("useCondition", 2);
		m.put("quantity", 10);
		m.put("begin_time", now);
		m.put("end_time", now + 86400L * 30L);
		return m;
	}
}