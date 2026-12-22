package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cn.shopex.ecshopx.common.orders.port.AdminOrderDetailDistributionSupportPort;
import cn.shopex.ecshopx.crossborder.mapper.OriginCountryMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemRelAttributesRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelPointAccessRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.ItemsRelAttrValuesQueryService.ItemDetailAttrData;
import cn.shopex.ecshopx.orders.repository.ShippingTemplatesQueryRepository;
import cn.shopex.ecshopx.point.service.PointMemberRuleReadService;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlatformItemsDetailCoreServiceSpecFrozenTest {

	@Mock ItemsRepository itemsRepository;
	@Mock ItemRelAttributesRepository itemRelAttributesRepository;
	@Mock ItemsRelAttrValuesQueryService itemsRelAttrValuesQueryService;
	@Mock ItemsRelCatsRepository itemsRelCatsRepository;
	@Mock ItemsRelPointAccessRepository itemsRelPointAccessRepository;
	@Mock PointMemberRuleReadService pointMemberRuleReadService;
	@Mock ItemsCategoryPathByItemService itemsCategoryPathByItemService;
	@Mock ItemsDetailIntroArticleService itemsDetailIntroArticleService;
	@Mock ItemsDetailVideoPicService itemsDetailVideoPicService;
	@Mock AdminOrderDetailDistributionSupportPort adminOrderDetailDistributionSupportPort;
	@Mock OriginCountryMapper originCountryMapper;
	@Mock CrossBorderItemTaxDetailService crossBorderItemTaxDetailService;
	@Mock ShippingTemplatesQueryRepository shippingTemplatesQueryRepository;
	@Mock ItemsMedicineService itemsMedicineService;
	@Mock ItemDetailScalarHelper itemDetailScalarHelper;

	private PlatformItemsDetailCoreService service;

	@BeforeEach
	void setUp() {
		service = new PlatformItemsDetailCoreService(
				itemsRepository,
				itemRelAttributesRepository,
				itemsRelAttrValuesQueryService,
				itemsRelCatsRepository,
				itemsRelPointAccessRepository,
				pointMemberRuleReadService,
				itemsCategoryPathByItemService,
				itemsDetailIntroArticleService,
				itemsDetailVideoPicService,
				adminOrderDetailDistributionSupportPort,
				originCountryMapper,
				crossBorderItemTaxDetailService,
				shippingTemplatesQueryRepository,
				itemsMedicineService,
				itemDetailScalarHelper);
	}

	@Test
	void applyItemSpecBlockForSupplier_includesPlatformStoreFrozenOnSpecRows() {
		Items sku = new Items();
		sku.setItemId(6773L);
		sku.setStore(1105);
		sku.setStoreFrozen(4);
		sku.setApproveStatus("onsale");

		ItemDetailAttrData ad = new ItemDetailAttrData();
		ad.itemSpecNested.computeIfAbsent(6773L, k -> new LinkedHashMap<>())
				.put(988L, Map.of("spec_id", 988L, "spec_value_name", "S"));

		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", 6773L);

		service.applyItemSpecBlockForSupplier(detail, ad, List.of(sku), 38L, sku, true);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> specs = (List<Map<String, Object>>) detail.get("spec_items");
		assertEquals(1, specs.size());
		assertEquals(1105, specs.get(0).get("store"));
		assertEquals(4, specs.get(0).get("store_frozen"));
	}
}
