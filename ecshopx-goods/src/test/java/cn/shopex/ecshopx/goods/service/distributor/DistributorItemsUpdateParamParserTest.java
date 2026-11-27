package cn.shopex.ecshopx.goods.service.distributor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.shopex.ecshopx.distribution.service.distributor.dto.DistributorItemsUpdateColumnPatch;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DistributorItemsUpdateParamParserTest {

	@Test
	@DisplayName("is_total_store 静默忽略，不进入写库 patch")
	void toColumnPatch_ignoresIsTotalStore() {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("distributor_id", 3370L);
		merged.put("goods_id", 10621L);
		merged.put("is_total_store", true);

		DistributorItemsUpdateParamParser.Parsed parsed = DistributorItemsUpdateParamParser.parse(merged);
		// feature 已有 ECX-11192：parse 阶段即丢弃 is_total_store 键
		assertFalse(parsed.isTotalStoreKeyPresent());

		DistributorItemsUpdateColumnPatch patch = DistributorItemsUpdateParamParser.toColumnPatch(parsed);
		assertTrue(patch.isTotalStore().isEmpty());
		assertFalse(patch.anyPresent());
	}

	@Test
	@DisplayName("goods_id 数组批量解析，其它字段仍可写")
	void parse_goodsIdArray_andOtherFieldsStillPatch() {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("distributor_id", 3370L);
		merged.put("goods_id", List.of(10621L, 8254L));
		merged.put("is_total_store", false);
		merged.put("is_can_sale", true);
		merged.put("store", 12L);

		DistributorItemsUpdateParamParser.Parsed parsed = DistributorItemsUpdateParamParser.parse(merged);
		assertTrue(parsed.multiGoodsIds().isPresent());
		assertEquals(List.of(10621L, 8254L), parsed.multiGoodsIds().get());

		DistributorItemsUpdateColumnPatch patch = DistributorItemsUpdateParamParser.toColumnPatch(parsed);
		assertTrue(patch.isTotalStore().isEmpty());
		assertEquals(Optional.of(true), patch.isCanSale());
		assertEquals(12L, patch.store().orElseThrow());
	}
}
