package cn.shopex.ecshopx.orders.service.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

class OrderPaidAssetConfirmServiceTest {

	@Test
	void confirmUnconfirmedPaidOrderAssetsUsesRequiresNew() throws Exception {
		Method method =
				OrderPaidAssetConfirmService.class.getMethod(
						"confirmUnconfirmedPaidOrderAssets", long.class, long.class, long.class, int.class);
		Transactional transactional = method.getAnnotation(Transactional.class);
		assertNotNull(transactional);
		assertEquals(Propagation.REQUIRES_NEW, transactional.propagation());
	}
}
