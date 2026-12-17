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
class DistributorItemsDetailMergeServiceSupplierOverlayTest {

	private static final long COMPANY = 3L;
	private static final long ITEM = 100L;
	private static final long SHOP = 50L;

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
	void merge_standard_supplierSku_keepsPlatformPriceAndStore() {
		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("default_item_id", ITEM);
		detail.put("supplier_id", 9L);
		detail.put("price", 5000);
		detail.put("store", 77);
		detail.put("approve_status", "onsale");
		detail.put("spec_items", List.of());
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);

		DistributorItems di = new DistributorItems();
		di.setItemId(ITEM);
		di.setDistributorId(SHOP);
		di.setIsTotalStore(true);
		di.setStore(0L);
		di.setPrice(0L);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(
						eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(di));

		Map<String, Object> out = service.merge(COMPANY, ITEM, SHOP, "wxapp", "standard", List.of());

		assertThat(out.get("price")).isEqualTo(5000);
		assertThat(out.get("store")).isEqualTo(77);
	}

	@Test
	void merge_standard_supplierSpecItems_keepsPlatformSkuPrice() {
		Map<String, Object> spec = new HashMap<>();
		spec.put("item_id", 101L);
		spec.put("price", 3200);
		spec.put("store", 10);
		spec.put("approve_status", "onsale");

		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("default_item_id", ITEM);
		detail.put("supplier_id", 9L);
		detail.put("price", 3200);
		detail.put("store", 10);
		detail.put("approve_status", "onsale");
		detail.put("spec_items", new ArrayList<>(List.of(spec)));
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);

		DistributorItems di = new DistributorItems();
		di.setItemId(101L);
		di.setDistributorId(SHOP);
		di.setIsTotalStore(true);
		di.setStore(0L);
		di.setPrice(0L);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(
						eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(di));

		Map<String, Object> out = service.merge(COMPANY, ITEM, SHOP, "wxapp", "standard", List.of());

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> specs = (List<Map<String, Object>>) out.get("spec_items");
		assertThat(specs).hasSize(1);
		assertThat(specs.get(0).get("price")).isEqualTo(3200);
		assertThat(specs.get(0).get("supplier_id")).isEqualTo(9L);
	}
	@Test
	void standardSupplierUsesShopPriceAndIndependentStock() {
		Map<String, Object> detail = new HashMap<>(Map.of(
				"item_id", ITEM, "default_item_id", ITEM, "supplier_id", 9L,
				"price", 5000, "store", 77, "approve_status", "onsale", "spec_items", List.of()));
		when(platformItemsDetailCoreService.build(eq(COMPANY), eq(ITEM), any(), anyList())).thenReturn(detail);
		DistributorItems shop = new DistributorItems();
		shop.setItemId(ITEM);
		shop.setDistributorId(SHOP);
		shop.setPrice(6500L);
		shop.setStore(8L);
		shop.setIsTotalStore(false);
		shop.setIsCanSale(true);
		shop.setGoodsCanSale(true);
		when(distributorItemsRepository.listByCompanyDistributorAndSkuScope(eq(COMPANY), eq(SHOP), eq(ITEM), any()))
				.thenReturn(List.of(shop));

		Map<String, Object> result = service.merge(COMPANY, ITEM, SHOP, "wxapp", "standard", List.of());
		assertThat(result.get("price")).isEqualTo(6500);
		assertThat(result.get("store")).isEqualTo(8);
	}

}
