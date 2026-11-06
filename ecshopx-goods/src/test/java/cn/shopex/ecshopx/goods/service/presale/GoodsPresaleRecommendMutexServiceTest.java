package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRule;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRuleMainItem;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRuleRecommendItem;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleMainItemMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleRecommendItemMapper;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10832 / F-209 预售 × 推荐互斥服务。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleRecommendMutexServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsRecommendRuleMapper ruleMapper;

	@Mock GoodsRecommendRuleMainItemMapper mainItemMapper;

	@Mock GoodsRecommendRuleRecommendItemMapper recommendItemMapper;

	@Mock GoodsRelationChangeLogMapper changeLogMapper;

	GoodsPresaleRecommendMutexService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleRecommendMutexService(ruleMapper, mainItemMapper, recommendItemMapper, changeLogMapper);
	}

	/** F-209 AC-001/004：存在进行中预售商品时推荐保存被阻止。 */
	@Test
	void assertGoodsRecommendableRejectsActivePresale() {
		assertThatThrownBy(() -> service.assertGoodsRecommendable(Set.of(GOODS_ID)))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售商品不允许配置推荐商品");

		assertThatCode(() -> service.assertGoodsRecommendable(Set.of())).doesNotThrowAnyException();
	}

	/** F-209 AC-002：主商品规则整条删除（含候选）并记审计。 */
	@Test
	void removeAllAsMainDeletesWholeRuleAndLogs() {
		GoodsRecommendRuleMainItem mainRow = new GoodsRecommendRuleMainItem();
		mainRow.setId(11L);
		mainRow.setRuleId(3L);
		when(mainItemMapper.selectList(any())).thenReturn(List.of(mainRow));

		GoodsRecommendRule rule = new GoodsRecommendRule();
		rule.setId(3L);
		rule.setRuleName("618推荐");
		when(ruleMapper.selectOne(any())).thenReturn(rule);
		when(recommendItemMapper.selectCount(any())).thenReturn(2L);

		int removed = service.removeAllRecommendRelations(COMPANY_ID, GOODS_ID, 77L);

		assertThat(removed).isEqualTo(3);
		verify(recommendItemMapper).delete(any());
		verify(ruleMapper).deleteById(3L);
		verify(changeLogMapper, times(1)).insert(any(GoodsRelationChangeLog.class));
	}

	/** F-209 AC-002：候选商品仅移除候选行，规则保留。 */
	@Test
	void removeAllAsCandidateDeletesOnlyCandidateRows() {
		when(mainItemMapper.selectList(any())).thenReturn(List.of());

		GoodsRecommendRuleRecommendItem candidate = new GoodsRecommendRuleRecommendItem();
		candidate.setId(22L);
		candidate.setRuleId(5L);
		when(recommendItemMapper.selectList(any())).thenReturn(List.of(candidate));

		int removed = service.removeAllRecommendRelations(COMPANY_ID, GOODS_ID, null);

		assertThat(removed).isEqualTo(1);
		verify(recommendItemMapper).deleteById(22L);
		verify(ruleMapper, never()).deleteById(anyLong());
		verify(changeLogMapper, times(1)).insert(any(GoodsRelationChangeLog.class));
	}

	/** 无推荐关系时空操作。 */
	@Test
	void removeAllWithoutRelationsIsNoOp() {
		when(mainItemMapper.selectList(any())).thenReturn(List.of());
		when(recommendItemMapper.selectList(any())).thenReturn(List.of());

		int removed = service.removeAllRecommendRelations(COMPANY_ID, GOODS_ID, null);

		assertThat(removed).isZero();
		verify(changeLogMapper, never()).insert(any(GoodsRelationChangeLog.class));
	}
}
