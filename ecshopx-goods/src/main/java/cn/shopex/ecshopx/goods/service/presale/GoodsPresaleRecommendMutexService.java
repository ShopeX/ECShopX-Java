package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRule;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRuleMainItem;
import cn.shopex.ecshopx.goods.domain.recommend.GoodsRecommendRuleRecommendItem;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleMainItemMapper;
import cn.shopex.ecshopx.goods.mapper.recommend.GoodsRecommendRuleRecommendItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售 × 推荐商品互斥服务（ECX-10832 / F-209）。
 *
 * <p>商品开启预售时在同一事务内清理其推荐关系（主商品规则整条删除、候选行删除）并记录审计；
 * 推荐侧保存由 {@code GoodsRecommendRuleAdminService} 经
 * {@link #assertGoodsRecommendable} 实时重校验（AC-004）。
 * 推荐查询当前为直查 DB（无缓存层，摸底复核 2026-11-06），故无缓存失效动作。
 */
@Service
public class GoodsPresaleRecommendMutexService {

	private static final Logger log = LoggerFactory.getLogger(GoodsPresaleRecommendMutexService.class);

	static final String RELATION_TYPE = "recommend";

	private final GoodsRecommendRuleMapper ruleMapper;

	private final GoodsRecommendRuleMainItemMapper mainItemMapper;

	private final GoodsRecommendRuleRecommendItemMapper recommendItemMapper;

	private final GoodsRelationChangeLogMapper changeLogMapper;

	public GoodsPresaleRecommendMutexService(
			GoodsRecommendRuleMapper ruleMapper,
			GoodsRecommendRuleMainItemMapper mainItemMapper,
			GoodsRecommendRuleRecommendItemMapper recommendItemMapper,
			GoodsRelationChangeLogMapper changeLogMapper) {
		this.ruleMapper = ruleMapper;
		this.mainItemMapper = mainItemMapper;
		this.recommendItemMapper = recommendItemMapper;
		this.changeLogMapper = changeLogMapper;
	}

	/**
	 * 推荐配置保存时的实时重校验（F-209 AC-001/004）：任一商品预售进行中即阻止。
	 *
	 * @param activePresaleGoodsIds 经 GoodsPresaleConfigRepository#findActivePresaleGoodsIds 查出的进行中预售商品
	 */
	public void assertGoodsRecommendable(Set<Long> activePresaleGoodsIds) {
		if (activePresaleGoodsIds != null && !activePresaleGoodsIds.isEmpty()) {
			throw new ResourceException("预售商品不允许配置推荐商品");
		}
	}

	/**
	 * 商品开启预售时清理其全部推荐关系（F-209 AC-002，调用方保证同事务）。
	 *
	 * <p>主商品规则：整条规则删除（主商品不可为预售商品）；候选商品：仅移除该商品的候选行。
	 * 每次删除记录 goods_relation_change_log；失败抛出由调用方整体回滚（AC-003）。
	 *
	 * @return 移除的推荐关系总数
	 */
	@Transactional(rollbackFor = Exception.class)
	public int removeAllRecommendRelations(long companyId, long goodsId, Long operatorId) {
		int now = (int) Instant.now().getEpochSecond();
		int removed = removeAsMainGoods(companyId, goodsId, operatorId, now);
		removed += removeAsCandidateGoods(companyId, goodsId, operatorId, now);
		if (removed > 0) {
			log.info("[presale-recommend-mutex] companyId={} goodsId={} removed={}", companyId, goodsId, removed);
		}
		return removed;
	}

	private int removeAsMainGoods(long companyId, long goodsId, Long operatorId, int now) {
		List<GoodsRecommendRuleMainItem> mainRows = mainItemMapper.selectList(
				new LambdaQueryWrapper<GoodsRecommendRuleMainItem>()
						.eq(GoodsRecommendRuleMainItem::getCompanyId, companyId)
						.eq(GoodsRecommendRuleMainItem::getGoodsId, goodsId));
		int removed = 0;
		for (GoodsRecommendRuleMainItem mainRow : mainRows) {
			GoodsRecommendRule rule = ruleMapper.selectOne(new LambdaQueryWrapper<GoodsRecommendRule>()
					.eq(GoodsRecommendRule::getCompanyId, companyId)
					.eq(GoodsRecommendRule::getId, mainRow.getRuleId()));
			long candidateCount = recommendItemMapper.selectCount(
					new LambdaQueryWrapper<GoodsRecommendRuleRecommendItem>()
							.eq(GoodsRecommendRuleRecommendItem::getCompanyId, companyId)
							.eq(GoodsRecommendRuleRecommendItem::getRuleId, mainRow.getRuleId()));
			mainItemMapper.delete(new LambdaQueryWrapper<GoodsRecommendRuleMainItem>()
					.eq(GoodsRecommendRuleMainItem::getId, mainRow.getId()));
			// 主商品删除后规则已无主体：连同候选一并清理
			recommendItemMapper.delete(new LambdaQueryWrapper<GoodsRecommendRuleRecommendItem>()
					.eq(GoodsRecommendRuleRecommendItem::getCompanyId, companyId)
					.eq(GoodsRecommendRuleRecommendItem::getRuleId, mainRow.getRuleId()));
			if (rule != null) {
				ruleMapper.deleteById(rule.getId());
			}
			insertLog(companyId, goodsId, operatorId, now, "main", rule == null
					? ("ruleId=" + mainRow.getRuleId())
					: ("ruleId=" + rule.getId() + ",ruleName=" + rule.getRuleName()));
			removed += 1 + (int) candidateCount;
		}
		return removed;
	}

	private int removeAsCandidateGoods(long companyId, long goodsId, Long operatorId, int now) {
		List<GoodsRecommendRuleRecommendItem> candidateRows = recommendItemMapper.selectList(
				new LambdaQueryWrapper<GoodsRecommendRuleRecommendItem>()
						.eq(GoodsRecommendRuleRecommendItem::getCompanyId, companyId)
						.eq(GoodsRecommendRuleRecommendItem::getGoodsId, goodsId));
		int removed = 0;
		for (GoodsRecommendRuleRecommendItem candidate : candidateRows) {
			recommendItemMapper.deleteById(candidate.getId());
			GoodsRecommendRule rule = ruleMapper.selectOne(new LambdaQueryWrapper<GoodsRecommendRule>()
					.eq(GoodsRecommendRule::getCompanyId, companyId)
					.eq(GoodsRecommendRule::getId, candidate.getRuleId()));
			insertLog(companyId, goodsId, operatorId, now, "candidate", rule == null
					? ("ruleId=" + candidate.getRuleId())
					: ("ruleId=" + rule.getId() + ",ruleName=" + rule.getRuleName()));
			removed++;
		}
		return removed;
	}

	private void insertLog(long companyId, long goodsId, Long operatorId, int now, String direction, String targetRef) {
		GoodsRelationChangeLog logRow = new GoodsRelationChangeLog();
		logRow.setCompanyId(companyId);
		logRow.setGoodsId(goodsId);
		logRow.setRelationType(RELATION_TYPE);
		logRow.setAction("removed");
		logRow.setTargetRef(abbreviate(targetRef));
		logRow.setDirection(direction);
		logRow.setOperatorId(operatorId);
		logRow.setReason("商品开启预售，按 F-209 清理推荐关系");
		logRow.setResult("success");
		logRow.setCreated(now);
		changeLogMapper.insert(logRow);
	}

	private static String abbreviate(String value) {
		if (value == null || value.length() <= 200) {
			return value;
		}
		return value.substring(0, 200);
	}
}
