package cn.shopex.ecshopx.orders.service.normal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.config.OrderAppPayTypeDescHolder;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.service.offline.OfflinePayAutoCancelSettingReadService;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrdersServiceOrderDataAssemblerPresaleTest {

	@Mock
	OrderAppPayTypeDescHolder appPayTypeDescHolder;

	@Mock
	OrderValiditySettingRedisReadService orderValiditySettingRedisReadService;

	@Mock
	OfflinePayAutoCancelSettingReadService offlinePayAutoCancelSettingReadService;

	private NormalOrdersServiceOrderDataAssembler assembler;

	@BeforeEach
	void setUp() {
		assembler =
				new NormalOrdersServiceOrderDataAssembler(
						appPayTypeDescHolder,
						new ObjectMapper(),
						orderValiditySettingRedisReadService,
						offlinePayAutoCancelSettingReadService);
		when(appPayTypeDescHolder.hasValidMap()).thenReturn(false);
	}

	@Test
	void toServiceOrderDataIncludesPresaleListFields() {
		NormalOrders order = new NormalOrders();
		order.setOrderId(9001L);
		order.setIsPresale(true);
		order.setPresaleSnapshot(
				"{\"presale_type\":\"deposit\",\"tail_start\":1790000000,\"tail_end\":1790008640}");
		Map<String, Object> data = assembler.toServiceOrderData(order);
		assertThat(data)
				.containsEntry("is_presale", true)
				.containsEntry("presale_type", "deposit")
				.containsEntry("presale_tail_start", 1790000000)
				.containsEntry("presale_tail_end", 1790008640);
	}
}