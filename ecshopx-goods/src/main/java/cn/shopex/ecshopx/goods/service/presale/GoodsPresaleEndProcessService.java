package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售结束自动处理（ECX-10820 遗留部分 / F-204 + N1，2026-11-05 拍板）。
 *
 * <p>触发 = 支付窗口截止（定金预售看 tail_end、全款预售看 full_end）；
 * 动作（单条同事务）= 预售库存全 SKU 清零 + 按 end_action 处理
 * （normal_sale→按普通商品售卖，无需动作 / offline→平台 approve_status=instock、供应商 is_market=0+approve_status=instock）+ 审计 + 已结束标记幂等。
 * 管理员手动关闭开关 ≠ 预售结束（数据保留可重开，enabled 不改动）。
 * 恢复推荐资格 = end_status 置 ended 后互斥口径不再拦截（F-209 AC-005），历史关系不自动恢复。
 * 单条失败 try/catch 隔离：fail_count 累加，连续 5 次置 end_status=failed 停止自动重试。
 */
@Service
public class GoodsPresaleEndProcessService {

	private static final Logger log = LoggerFactory.getLogger(GoodsPresaleEndProcessService.class);

	/** 单次扫描处理上限，防止长事务；余量由下次调度继续。 */
	private static final int BATCH_LIMIT = 100;

	/** 连续失败阈值：达阈值置 failed，停止自动重试（需人工排查后重置）。 */
	private static final int FAIL_LIMIT = 5;

	static final String RELATION_TYPE = "end_process";

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	private final GoodsPresaleStockService stockService;

	private final ItemsRepository itemsRepository;

	private final SupplierItemsRepository supplierItemsRepository;

	private final GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver;

	private final GoodsRelationChangeLogMapper changeLogMapper;

	public GoodsPresaleEndProcessService(
			GoodsPresaleConfigRepository presaleConfigRepository,
			GoodsPresaleStockService stockService,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver,
			GoodsRelationChangeLogMapper changeLogMapper) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.stockService = stockService;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.supplierEndTargetResolver = supplierEndTargetResolver;
		this.changeLogMapper = changeLogMapper;
	}

	/** 扫描并处理到期的预售结束，返回成功条数；单条失败不阻断整批。 */
	public int processDuePresales() {
		int now = (int) Instant.now().getEpochSecond();
		List<GoodsPresaleConfig> dueList = presaleConfigRepository.listDueForEndProcessing(now, BATCH_LIMIT);
		int succeeded = 0;
		for (GoodsPresaleConfig config : dueList) {
			try {
				processOne(config, now);
				succeeded++;
			} catch (Exception e) {
				log.error("[presale-end] companyId={} goodsId={} failed", config.getCompanyId(), config.getGoodsId(), e);
				int nextFailCount = (config.getFailCount() == null ? 0 : config.getFailCount()) + 1;
				String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
				presaleConfigRepository.markFailed(config.getId(), now, nextFailCount, abbreviate(message));
			}
		}
		return succeeded;
	}

	/** 单条结束处理：清库存 → 下架（如配置）→ 审计 → 幂等标记结束。 */
	@Transactional(rollbackFor = Exception.class)
	public void processOne(GoodsPresaleConfig config, int now) {
		long companyId = config.getCompanyId();
		long goodsId = config.getGoodsId();
		if (!"ended".equals(config.getEndStatus())) {
			int cleared = stockService.clearByGoods(companyId, goodsId);
			var supplierItemIds = supplierEndTargetResolver.resolveSupplierItemIds(companyId, goodsId);
			if (cleared == 0 && supplierItemIds.isEmpty()) {
				log.warn(
						"[presale-end] companyId={} goodsId={} no platform/supplier SKU matched for stock clear",
						companyId,
						goodsId);
			}
			if ("offline".equals(config.getEndAction())) {
				offlineGoods(companyId, goodsId, supplierItemIds);
			}
			insertLog(config, now);
			if (!presaleConfigRepository.markEnded(config.getId(), now)) {
				// 并发下已被其它节点标记结束：视为成功（幂等）
				log.info("[presale-end] companyId={} goodsId={} already marked ended", companyId, goodsId);
			}
		}
	}

	private void offlineGoods(long companyId, long goodsId, List<Long> supplierItemIds) {
		int platformUpdated = itemsRepository.updateApproveStatusByCompanyAndGoods(companyId, goodsId, "instock");
		int supplierUpdated =
				supplierItemsRepository.offlineForPresaleEndByCompanyAndItemIds(companyId, supplierItemIds);
		if (platformUpdated <= 0 && supplierUpdated <= 0 && !alreadyOffline(companyId, goodsId, supplierItemIds)) {
			throw new ResourceException("预售结束下架失败：商品 SKU 状态未变更");
		}
	}

	/** 平台/供应商 SKU 已是下架态（instock + 供应不可售）时，更新行数为 0 仍视为成功。 */
	private boolean alreadyOffline(long companyId, long goodsId, List<Long> supplierItemIds) {
		for (Items platform : itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false)) {
			if (platform.getApproveStatus() != null && !"instock".equals(platform.getApproveStatus())) {
				return false;
			}
		}
		if (supplierItemIds == null || supplierItemIds.isEmpty()) {
			return true;
		}
		for (Long supplierItemId : supplierItemIds) {
			if (supplierItemId == null || supplierItemId <= 0L) {
				continue;
			}
			SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
			if (row == null) {
				continue;
			}
			if (row.getIsMarket() != null && row.getIsMarket() == 1) {
				return false;
			}
			if (row.getApproveStatus() != null && !"instock".equals(row.getApproveStatus())) {
				return false;
			}
		}
		return true;
	}

	private void insertLog(GoodsPresaleConfig config, int now) {
		GoodsRelationChangeLog logRow = new GoodsRelationChangeLog();
		logRow.setCompanyId(config.getCompanyId());
		logRow.setGoodsId(config.getGoodsId());
		logRow.setRelationType(RELATION_TYPE);
		logRow.setAction("offline".equals(config.getEndAction()) ? "offline" : "cleared");
		logRow.setTargetRef("endAction=" + config.getEndAction());
		logRow.setDirection(null);
		logRow.setOperatorId(null);
		logRow.setReason("支付窗口截止，预售自动结束（清零预售库存 + end_action 处理）");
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
