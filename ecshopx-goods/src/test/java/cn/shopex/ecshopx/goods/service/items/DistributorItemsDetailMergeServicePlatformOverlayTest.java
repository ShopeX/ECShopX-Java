package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.orders.port.AdminOrderDetailDistributionSupportPort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DistributorItemsDetailMergeServicePlatformOverlayTest {

	private static final long COMPANY = 3L;
	private static final long ITEM = 100L;
	private static final long SHOP = 50L;

	@Mock PlatformItemsDetailCoreService platformItemsDetailCoreService;
	@Mock DistributorItemsRepository distributorItemsRepository;
	@Mock AdminOrderDetailDistributionSupportPort adminOrderDetailDistributionSupportPort;

	private DistributorItemsDetailMergeService service;

	@BeforeEach
	void setUp() {
		service = new DistributorItemsDetailMergeService(
				platformItemsDetailCoreService, distributorItemsRepository, adminOrderDetailDistributionSupportPort);
	}

	@Test
	void merge_platform_ignoresDistributorItemsTotalStoreFlag() {
		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("default_item_id", ITEM);
		detail.put("store", 888);
		detail.put("approve_status", "onsale");
		detail.put("spec_items", List.of());
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);

		DistributorItems di = new DistributorItems();
		di.setItemId(ITEM);
		di.setDistributorId(SHOP);
		di.setIsTotalStore(true);
		di.setStore(1L);
		di.setPrice(9900L);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(
						eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(di));

		Map<String, Object> out =
				service.merge(COMPANY, ITEM, SHOP, "wxapp", "platform", List.of());

		assertThat(out.get("store")).isEqualTo(888);
		assertThat(out.containsKey("is_total_store")).isFalse();
		assertThat(out.get("price")).isEqualTo(9900);
		assertThat(out.get("distributor_sale_status")).isEqualTo(true);
	}
}