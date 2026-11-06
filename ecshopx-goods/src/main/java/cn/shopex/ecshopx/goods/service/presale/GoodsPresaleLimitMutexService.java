package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.promotions.domain.LimitItemPromotions;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.mapper.LimitItemPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售 × 限购活动互斥（ECX-10977 / F-211，预售侧）。
 *
 * <p>开启预售前检测「生效或未结束（end_time ≥ now）」的限购活动引用（摸底 §15.2 口径）：
 * 命中且未确认 → 抛 PRESALE_LIMIT_CONFLICT（含活动名清单，不落库）；
 * 管理员确认（confirm_remove_from_limit_activities=true）→ 同事务剔除全部命中关系 + 审计，
 * 任一失败整体回滚（AC-002/004）。关闭预售不自动恢复历史关系（AC-006）。
 * 限购活动侧入口拦截（创建/保存/导入）与选品过滤在 promotions 侧与 ItemsController（后续接线）。
 */
@Service
public class GoodsPresaleLimitMutexService {

	static final String RELATION_TYPE = "limit";

	private final LimitItemPromotionsMapper limitItemPromotionsMapper;

	private final LimitPromotionsMapper limitPromotionsMapper;

	private final ItemsRepository itemsRepository;

	private final GoodsRelationChangeLogMapper changeLogMapper;

	public GoodsPresaleLimitMutexService(
			LimitItemPromotionsMapper limitItemPromotionsMapper,
			LimitPromotionsMapper limitPromotionsMapper,
			ItemsRepository itemsRepository,
			GoodsRelationChangeLogMapper changeLogMapper) {
		this.limitItemPromotionsMapper = limitItemPromotionsMapper;
		this.limitPromotionsMapper = limitPromotionsMapper;
		this.itemsRepository = itemsRepository;
		this.changeLogMapper = changeLogMapper;
	}

	/** 检测商品被「生效或未结束」限购活动引用的清单（limit_id/limit_name/item_id）。 */
	public List<Map<String, Object>> detectActiveLimitRefs(long companyId, long goodsId, int now) {
		List<Long> itemIds = itemIdsOf(companyId, goodsId);
		if (itemIds.isEmpty()) {
			return List.of();
		}
		List<LimitItemPromotions> rows = limitItemPromotionsMapper.selectList(
				new LambdaQueryWrapper<LimitItemPromotions>()
						.eq(LimitItemPromotions::getCompanyId, companyId)
						.in(LimitItemPromotions::getItemId, itemIds)
						.ge(LimitItemPromotions::getEndTime, now));
		List<Map<String, Object>> refs = new ArrayList<>();
		for (LimitItemPromotions row : rows) {
			LimitPromotions activity = limitPromotionsMapper.selectOne(
					new LambdaQueryWrapper<LimitPromotions>()
							.eq(LimitPromotions::getCompanyId, companyId)
							.eq(LimitPromotions::getLimitId, row.getLimitId()));
			Map<String, Object> ref = new LinkedHashMap<>();
			ref.put("limit_id", row.getLimitId());
			ref.put("limit_name", activity == null ? "" : activity.getLimitName());
			ref.put("item_id", row.getItemId());
			refs.add(ref);
		}
		return refs;
	}

	/** 同事务剔除该商品命中的全部限购活动关系并记审计（AC-002/004），返回剔除行数。 */
	@Transactional(rollbackFor = Exception.class)
	public int removeFromLimitActivities(long companyId, long goodsId, Long operatorId) {
		int now = (int) Instant.now().getEpochSecond();
		List<Map<String, Object>> refs = detectActiveLimitRefs(companyId, goodsId, now);
		int removed = 0;
		for (Map<String, Object> ref : refs) {
			long itemId = ((Number) ref.get("item_id")).longValue();
			int deleted = limitItemPromotionsMapper.delete(new LambdaQueryWrapper<LimitItemPromotions>()
					.eq(LimitItemPromotions::getCompanyId, companyId)
					.eq(LimitItemPromotions::getItemId, itemId)
					.ge(LimitItemPromotions::getEndTime, now));
			if (deleted > 0) {
				insertLog(companyId, goodsId, operatorId, now,
						"limitId=" + ref.get("limit_id") + ",limitName=" + ref.get("limit_name"));
				removed += deleted;
			}
		}
		return removed;
	}

	private List<Long> itemIdsOf(long companyId, long goodsId) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		return skus.stream().map(Items::getItemId).toList();
	}

	private void insertLog(long companyId, long goodsId, Long operatorId, int now, String targetRef) {
		GoodsRelationChangeLog logRow = new GoodsRelationChangeLog();
		logRow.setCompanyId(companyId);
		logRow.setGoodsId(goodsId);
		logRow.setRelationType(RELATION_TYPE);
		logRow.setAction("removed");
		logRow.setTargetRef(targetRef);
		logRow.setDirection("candidate");
		logRow.setOperatorId(operatorId);
		logRow.setReason("商品开启预售，管理员确认后从限购活动中剔除（F-211）");
		logRow.setResult("success");
		logRow.setCreated(now);
		changeLogMapper.insert(logRow);
	}
}
