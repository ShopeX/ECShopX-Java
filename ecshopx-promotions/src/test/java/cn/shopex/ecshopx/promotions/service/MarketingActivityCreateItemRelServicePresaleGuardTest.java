package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.MarketingActivityCatalogAccess;
import cn.shopex.ecshopx.promotions.domain.MarketingActivityItems;
import cn.shopex.ecshopx.promotions.domain.MarketingGiftItems;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityItemsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingGiftItemsMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-11325：营销活动绑品/赠品排斥预售。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MarketingActivityCreateItemRelServicePresaleGuardTest {

	@Mock MarketingActivityItemsMapper marketingActivityItemsMapper;
	@Mock MarketingGiftItemsMapper marketingGiftItemsMapper;
	@Mock MarketingActivityCatalogAccess marketingActivityCatalogAccess;
	@Mock PresalePromotionItemGuard presalePromotionItemGuard;

	MarketingActivityCreateItemRelService service;

	@BeforeEach
	void setUp() {
		service =
				new MarketingActivityCreateItemRelService(
						marketingActivityItemsMapper,
						marketingGiftItemsMapper,
						marketingActivityCatalogAccess,
						presalePromotionItemGuard);
		when(marketingActivityCatalogAccess.loadSkuItemsList(anyLong(), any()))
				.thenReturn(Map.of("list", List.of()));
		when(marketingActivityItemsMapper.insert(org.mockito.ArgumentMatchers.any(MarketingActivityItems.class)))
				.thenReturn(1);
		when(marketingGiftItemsMapper.insert(org.mockito.ArgumentMatchers.any(MarketingGiftItems.class)))
				.thenReturn(1);
	}

	@Test
	void fullGiftMainItemsGuarded() {
		doThrow(new ResourceException("预售商品不可加入该促销活动"))
				.when(presalePromotionItemGuard)
				.assertNoActivePresaleItems(eq(9L), eq(List.of(101L)), anyString());

		Map<String, Object> activity = baseActivity();
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("marketing_type", "full_gift");
		params.put("use_bound", 1);
		params.put("item_ids", List.of(101L));

		assertThatThrownBy(() -> service.createMarketingItemRel(activity, params))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售商品不可加入该促销活动");
	}

	@Test
	void fullMinusMainItemsNotGuarded() {
		Map<String, Object> activity = baseActivity();
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("marketing_type", "full_minus");
		params.put("use_bound", 1);
		params.put("item_ids", List.of(101L));

		service.createMarketingItemRel(activity, params);

		verify(presalePromotionItemGuard, never())
				.assertNoActivePresaleItems(anyLong(), anyCollection(), anyString());
	}

	@Test
	void giftsAlwaysGuarded() {
		doThrow(new ResourceException("预售商品不可设为促销赠品"))
				.when(presalePromotionItemGuard)
				.assertNoActivePresaleItems(eq(9L), eq(List.of(202L)), anyString());

		Map<String, Object> activity = baseActivity();
		Map<String, Object> params = new LinkedHashMap<>();
		params.put("marketing_type", "full_gift");
		params.put("gifts", List.of(Map.of("item_id", 202L, "price", "1", "store", 1, "gift_num", 1)));

		assertThatThrownBy(() -> service.createMarketingGiftItemRel(activity, params))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售商品不可设为促销赠品");
	}

	private static Map<String, Object> baseActivity() {
		Map<String, Object> activity = new LinkedHashMap<>();
		activity.put("company_id", 9L);
		activity.put("marketing_id", 88L);
		activity.put("start_time", 1);
		activity.put("end_time", 999999999);
		activity.put("condition_type", "totalfee");
		return activity;
	}
}
