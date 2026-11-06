package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.promotions.domain.LimitItemPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10977 / F-211 预售 × 限购活动互斥（预售侧检测与剔除）。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleLimitMutexServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;
	private static final int NOW = 1_800_000_000;

	@Mock LimitItemPromotionsMapper limitItemPromotionsMapper;

	@Mock LimitPromotionsMapper limitPromotionsMapper;

	@Mock ItemsRepository itemsRepository;

	@Mock GoodsRelationChangeLogMapper changeLogMapper;

	GoodsPresaleLimitMutexService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleLimitMutexService(
				limitItemPromotionsMapper, limitPromotionsMapper, itemsRepository, changeLogMapper);
	}

	private Items sku(long itemId) {
		Items it = new Items();
		it.setItemId(itemId);
		return it;
	}

	private LimitItemPromotions limitRow(long limitId, long itemId, int endTime) {
		LimitItemPromotions r = new LimitItemPromotions();
		r.setLimitId(limitId);
		r.setItemId(itemId);
		r.setEndTime(endTime);
		r.setCompanyId(COMPANY_ID);
		return r;
	}

	/** 命中未结束限购活动 → 返回活动清单（含名称）。 */
	@Test
	void detectReturnsActiveLimitRefsWithNames() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L)));
		when(limitItemPromotionsMapper.selectList(any()))
				.thenReturn(List.of(limitRow(501L, 3001L, NOW + 100)));
		LimitPromotions activity = new LimitPromotions();
		activity.setLimitId(501L);
		activity.setLimitName("限时限量购-618");
		when(limitPromotionsMapper.selectOne(any())).thenReturn(activity);

		List<Map<String, Object>> refs = service.detectActiveLimitRefs(COMPANY_ID, GOODS_ID, NOW);

		assertThat(refs).hasSize(1);
		assertThat(refs.get(0)).containsEntry("limit_id", 501L)
				.containsEntry("limit_name", "限时限量购-618");
	}

	/** 已结束活动不拦（end_time < now）。 */
	@Test
	void detectIgnoresEndedActivities() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L)));
		when(limitItemPromotionsMapper.selectList(any())).thenReturn(List.of());

		assertThat(service.detectActiveLimitRefs(COMPANY_ID, GOODS_ID, NOW)).isEmpty();
	}

	/** AC-002/004：确认后同事务剔除全部命中关系并逐条审计。 */
	@Test
	void removeDeletesActiveRowsAndWritesAudit() {
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of(sku(3001L), sku(3002L)));
		when(limitItemPromotionsMapper.selectList(any()))
				.thenReturn(List.of(limitRow(501L, 3001L, NOW + 100), limitRow(502L, 3002L, NOW + 200)));
		when(limitPromotionsMapper.selectOne(any())).thenReturn(null);
		when(limitItemPromotionsMapper.delete(any())).thenReturn(1);

		int removed = service.removeFromLimitActivities(COMPANY_ID, GOODS_ID, 77L);

		assertThat(removed).isEqualTo(2);
		verify(limitItemPromotionsMapper, times(2)).delete(any());
		verify(changeLogMapper, times(2)).insert(any(GoodsRelationChangeLog.class));
	}
}
