package cn.shopex.ecshopx.promotions.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.promotions.domain.PromotionGroupsActivity;
import cn.shopex.ecshopx.promotions.domain.PromotionGroupsRelGoods;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PromotionGroupsActivityAdminRowAssemblerFrozenTest {

	@Mock private PromotionGroupsRelGoodsReadService relGoodsReadService;

	@Test
	void toRow_includesActivityStoreFrozenOnItems() {
		PromotionGroupsRelGoods rel = new PromotionGroupsRelGoods();
		rel.setItemId(200L);
		rel.setActivityPrice(1000L);
		rel.setActivityStore(25L);
		rel.setActivityStoreFrozen(6L);
		when(relGoodsReadService.listByActivityId(eq(38L), eq(9L))).thenReturn(List.of(rel));

		PromotionGroupsActivity activity = new PromotionGroupsActivity();
		activity.setCompanyId(38L);
		activity.setGroupsActivityId(9L);
		activity.setStore(25L);
		activity.setBeginTime(1L);
		activity.setEndTime(100L);

		PromotionGroupsActivityAdminRowAssembler assembler =
				new PromotionGroupsActivityAdminRowAssembler(relGoodsReadService);
		Map<String, Object> row = assembler.toRow(activity, 50);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> items = (List<Map<String, Object>>) row.get("items");
		assertEquals(25L, items.get(0).get("store"));
		assertEquals(6L, items.get(0).get("store_frozen"));
	}
}
