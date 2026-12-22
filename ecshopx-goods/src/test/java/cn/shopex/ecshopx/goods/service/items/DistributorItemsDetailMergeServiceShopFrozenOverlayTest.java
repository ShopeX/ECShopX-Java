package cn.shopex.ecshopx.goods.service.items;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.orders.port.AdminOrderDetailDistributionSupportPort;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DistributorItemsDetailMergeServiceShopFrozenOverlayTest {

	private static final long COMPANY = 38L;
	private static final long ITEM = 6773L;
	private static final long SPEC = 6774L;
	private static final long SHOP = 129L;

	@Mock PlatformItemsDetailCoreService platformItemsDetailCoreService;
	@Mock DistributorItemsRepository distributorItemsRepository;
	@Mock AdminOrderDetailDistributionSupportPort adminOrderDetailDistributionSupportPort;

	private DistributorItemsDetailMergeService service;

	@BeforeEach
	void setUp() {
		service =
				new DistributorItemsDetailMergeService(
						platformItemsDetailCoreService,
						distributorItemsRepository,
						adminOrderDetailDistributionSupportPort);
	}

	@Test
	void merge_independentShopStore_overlaysShopBookAndFrozenTogether() {
		Map<String, Object> specMain = new HashMap<>();
		specMain.put("item_id", ITEM);
		specMain.put("store", 1105);
		specMain.put("store_frozen", 0);
		specMain.put("approve_status", "onsale");

		Map<String, Object> specOther = new HashMap<>();
		specOther.put("item_id", SPEC);
		specOther.put("store", 1111);
		specOther.put("store_frozen", 2);
		specOther.put("approve_status", "onsale");

		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("default_item_id", ITEM);
		detail.put("store", 1105);
		detail.put("store_frozen", 0);
		detail.put("approve_status", "onsale");
		detail.put("spec_items", new ArrayList<>(List.of(specMain, specOther)));
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);

		DistributorItems shopMain = shopRow(ITEM, 10L, 1L);
		DistributorItems shopOther = shopRow(SPEC, 0L, 0L);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(
						eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(shopMain, shopOther));

		Map<String, Object> out = service.merge(COMPANY, ITEM, SHOP, "wxapp", "standard", List.of());

		assertThat(out.get("store")).isEqualTo(10);
		assertThat(out.get("store_frozen")).isEqualTo(1);
		assertThat(out.get("logistics_store")).isEqualTo(1105);
		assertThat(out.get("logistics_store_frozen")).isEqualTo(0);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> specs = (List<Map<String, Object>>) out.get("spec_items");
		assertThat(specs.get(0).get("store")).isEqualTo(10);
		assertThat(specs.get(0).get("store_frozen")).isEqualTo(1);
		assertThat(specs.get(0).get("logistics_store")).isEqualTo(1105);
		assertThat(specs.get(0).get("logistics_store_frozen")).isEqualTo(0);
		assertThat(specs.get(1).get("store")).isEqualTo(0);
		assertThat(specs.get(1).get("store_frozen")).isEqualTo(0);
		assertThat(specs.get(1).get("logistics_store")).isEqualTo(1111);
		assertThat(specs.get(1).get("logistics_store_frozen")).isEqualTo(2);
	}

	@Test
	void merge_totalStore_keepsPlatformBookAndFrozen() {
		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("default_item_id", ITEM);
		detail.put("store", 1105);
		detail.put("store_frozen", 3);
		detail.put("approve_status", "onsale");
		detail.put("spec_items", List.of());
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);

		DistributorItems shop = shopRow(ITEM, 10L, 1L);
		shop.setIsTotalStore(true);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(
						eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(shop));

		Map<String, Object> out = service.merge(COMPANY, ITEM, SHOP, "wxapp", "b2c", List.of());

		assertThat(out.get("store")).isEqualTo(1105);
		assertThat(out.get("store_frozen")).isEqualTo(3);
	}

	private static DistributorItems shopRow(long itemId, long store, long frozen) {
		DistributorItems di = new DistributorItems();
		di.setItemId(itemId);
		di.setDistributorId(SHOP);
		di.setIsTotalStore(false);
		di.setStore(store);
		di.setStoreFrozen(frozen);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		return di;
	}
}
