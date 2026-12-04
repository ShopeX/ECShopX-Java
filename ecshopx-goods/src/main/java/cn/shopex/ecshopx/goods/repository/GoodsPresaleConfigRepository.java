package cn.shopex.ecshopx.goods.repository;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.mapper.GoodsPresaleConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 商品级预售配置仓储（ECX-10653）。一行一商品：company_id + goods_id 唯一。 */
@Repository
public class GoodsPresaleConfigRepository {

	private final GoodsPresaleConfigMapper mapper;

	public GoodsPresaleConfigRepository(GoodsPresaleConfigMapper mapper) {
		this.mapper = mapper;
	}

	public GoodsPresaleConfig findByCompanyAndGoods(long companyId, long goodsId) {
		LambdaQueryWrapper<GoodsPresaleConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPresaleConfig::getCompanyId, companyId)
				.eq(GoodsPresaleConfig::getGoodsId, goodsId);
		return mapper.selectOne(w);
	}

	/** 新增或更新配置（upsert，保持一行一商品）。 */
	public void save(GoodsPresaleConfig config) {
		if (config.getId() == null) {
			mapper.insert(config);
		} else {
			mapper.updateById(config);
		}
	}

	/**
	 * 查指定商品中「预售进行中」的集合（F-209/F-210 互斥口径）：enabled=1 且 end_status != ended。
	 *
	 * <p>管理员手动关闭开关（enabled=0）不算预售中；预售结束标记（end_status=ended）恢复推荐/赠品资格。
	 */
	public Set<Long> findActivePresaleGoodsIds(long companyId, Collection<Long> goodsIds) {
		if (goodsIds == null || goodsIds.isEmpty()) {
			return Set.of();
		}
		LambdaQueryWrapper<GoodsPresaleConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPresaleConfig::getCompanyId, companyId)
				.in(GoodsPresaleConfig::getGoodsId, goodsIds)
				.eq(GoodsPresaleConfig::getEnabled, true)
				.ne(GoodsPresaleConfig::getEndStatus, "ended")
				.select(GoodsPresaleConfig::getGoodsId);
		return mapper.selectList(w).stream()
				.map(GoodsPresaleConfig::getGoodsId)
				.collect(Collectors.toSet());
	}

	/** 查指定商品中「预售进行中」的配置行（列表标识富化用）：enabled=1 且 end_status != ended。 */
	public List<GoodsPresaleConfig> findActivePresaleConfigs(long companyId, java.util.Collection<Long> goodsIds) {
		LambdaQueryWrapper<GoodsPresaleConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPresaleConfig::getCompanyId, companyId)
				.in(GoodsPresaleConfig::getGoodsId, goodsIds)
				.eq(GoodsPresaleConfig::getEnabled, true)
				.ne(GoodsPresaleConfig::getEndStatus, "ended");
		return mapper.selectList(w);
	}

	/** 查到期的预售结束处理候选（F-204/N1）：开关开、未标记结束、支付窗口已截止。 */
	public List<GoodsPresaleConfig> listDueForEndProcessing(int now, int limit) {
		LambdaQueryWrapper<GoodsPresaleConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPresaleConfig::getEnabled, true)
				.in(GoodsPresaleConfig::getEndStatus, "running", "failed")
				.and(q -> q.and(d -> d.eq(GoodsPresaleConfig::getPresaleType, "deposit")
						.and(t -> t.and(a -> a.isNotNull(GoodsPresaleConfig::getTailEnd)
										.lt(GoodsPresaleConfig::getTailEnd, now))
								.or(a -> a.isNull(GoodsPresaleConfig::getTailEnd)
										.isNotNull(GoodsPresaleConfig::getDepositEnd)
										.lt(GoodsPresaleConfig::getDepositEnd, now))))
					.or(f -> f.eq(GoodsPresaleConfig::getPresaleType, "full")
							.isNotNull(GoodsPresaleConfig::getFullEnd)
							.lt(GoodsPresaleConfig::getFullEnd, now)))
				.last("LIMIT " + Math.max(1, limit));
		return mapper.selectList(w);
	}

	/** 标记预售结束（幂等：running/failed → ended），返回是否生效。 */
	public boolean markEnded(long id, int now) {
		LambdaUpdateWrapper<GoodsPresaleConfig> u = new LambdaUpdateWrapper<>();
		u.eq(GoodsPresaleConfig::getId, id).in(GoodsPresaleConfig::getEndStatus, "running", "failed");
		u.set(GoodsPresaleConfig::getEndStatus, "ended");
		u.set(GoodsPresaleConfig::getEndedAt, now);
		u.set(GoodsPresaleConfig::getFailCount, 0);
		u.set(GoodsPresaleConfig::getLastError, null);
		u.set(GoodsPresaleConfig::getUpdated, now);
		return mapper.update(null, u) > 0;
	}

	/** 记录结束处理失败；连续失败达阈值置 failed 停止自动重试，返回最新 fail_count。 */
	public int markFailed(long id, int now, int nextFailCount, String lastError) {
		LambdaUpdateWrapper<GoodsPresaleConfig> u = new LambdaUpdateWrapper<>();
		u.eq(GoodsPresaleConfig::getId, id);
		u.set(GoodsPresaleConfig::getFailCount, nextFailCount);
		u.set(GoodsPresaleConfig::getLastError, lastError);
		u.set(GoodsPresaleConfig::getUpdated, now);
		if (nextFailCount >= 5) {
			u.set(GoodsPresaleConfig::getEndStatus, "failed");
		}
		mapper.update(null, u);
		return nextFailCount;
	}
}
