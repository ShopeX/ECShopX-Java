package cn.shopex.ecshopx.goods.service.wxapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRelTagsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.domain.SeckillRelGoods;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.PromotionGroupsActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.PromotionGroupsRelGoodsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillRelGoodsMapper;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityAdminRowAssembler;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsTeamItemsListService;
import cn.shopex.ecshopx.promotions.service.SeckillActivityCreateService;
import cn.shopex.ecshopx.promotions.service.systemtag.MemberCrowdMatcher;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillActivityItemStoreReadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WxappGoodsItemsDetailPromotionActivitySeckillBookStoreTest {

	@Mock private ItemsRepository itemsRepository;
	@Mock private SeckillRelGoodsMapper seckillRelGoodsMapper;
	@Mock private SeckillActivityMapper seckillActivityMapper;
	@Mock private WxappSeckillActivityItemStoreReadService wxappSeckillActivityItemStoreReadService;
	@Mock private PromotionGroupsActivityMapper promotionGroupsActivityMapper;
	@Mock private PromotionGroupsRelGoodsMapper promotionGroupsRelGoodsMapper;
	@Mock private PromotionGroupsTeamItemsListService promotionGroupsTeamItemsListService;
	@Mock private LimitItemPromotionsMapper limitItemPromotionsMapper;
	@Mock private LimitPromotionsMapper limitPromotionsMapper;
	@Mock private ItemsRelTagsRepository itemsRelTagsRepository;
	@Mock private SeckillActivityCreateService seckillActivityCreateService;
	@Mock private PromotionGroupsActivityAdminRowAssembler promotionGroupsActivityAdminRowAssembler;
	@Mock private MemberCrowdMatcher memberCrowdMatcher;

	private WxappGoodsItemsDetailPromotionActivityService service;

	@BeforeEach
	void setUp() {
		service =
				new WxappGoodsItemsDetailPromotionActivityService(
						itemsRepository,
						seckillRelGoodsMapper,
						seckillActivityMapper,
						wxappSeckillActivityItemStoreReadService,
						promotionGroupsActivityMapper,
						promotionGroupsRelGoodsMapper,
						promotionGroupsTeamItemsListService,
						limitItemPromotionsMapper,
						limitPromotionsMapper,
						itemsRelTagsRepository,
						seckillActivityCreateService,
						promotionGroupsActivityAdminRowAssembler,
						new ObjectMapper(),
						memberCrowdMatcher);
	}

	@Test
	void seckillDetail_storeIsActivityBook_notSalesDeducted() {
		long companyId = 1L;
		long itemId = 16L;
		Items item = new Items();
		item.setItemId(itemId);
		item.setPrice(100);
		when(itemsRepository.getByItemIdAndCompany(itemId, companyId)).thenReturn(item);
		SeckillRelGoods rel = new SeckillRelGoods();
		rel.setItemId(itemId);
		rel.setSeckillId(9L);
		rel.setSeckillType("normal");
		rel.setActivityStore(10);
		rel.setActivityStoreFrozen(10);
		rel.setSalesStore(0);
		when(seckillRelGoodsMapper.selectList(any())).thenReturn(List.of(rel));

		SeckillActivity act = new SeckillActivity();
		act.setSeckillType("normal");
		act.setSourceId(0L);
		when(seckillActivityMapper.selectById(9L)).thenReturn(act);
		when(memberCrowdMatcher.matchesLimitedTimeSale(anyLong(), anyLong(), anyString(), any(), any()))
				.thenReturn(true);
		when(seckillActivityCreateService.buildGoodsDetailSeckillActivityInfo(act))
				.thenReturn(new LinkedHashMap<>());

		Map<String, Object> activity =
				service.getCurrentActivityByItemId(companyId, itemId, 0L, 0L);
		@SuppressWarnings("unchecked")
		Map<String, Map<String, Object>> list =
				(Map<String, Map<String, Object>>) ((Map<?, ?>) activity.get("list"));
		assertEquals(10L, ((Number) list.get(String.valueOf(itemId)).get("store")).longValue());
	}
}