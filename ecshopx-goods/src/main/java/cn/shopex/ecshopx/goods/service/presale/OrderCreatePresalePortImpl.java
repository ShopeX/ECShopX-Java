package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePresalePort;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderPrepareParams;
import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 预售下单准备实现（ECX-10797 / F-103，方案 A 挂载点）。
 *
 * <p>链路（开发逻辑整理 §6 / v0.5.1 单扣口径）：
 * 窗口校验（未开启返回开始时间 / 已截止拒单）→ 会员等级校验（special_user_only）→
 * 限购资格校验（已购定金后合计 vs limit_num，独立于库存）→
 * 预售库存条件原子扣减（多 SKU 部分失败回滚已扣，AC-004）→ 规则/金额快照（AC-002）。
 * 普通库存不参与（v0.5.1）；优惠/积分/储值拆分由 10824 增量写入节点与快照。
 */
@Service
public class OrderCreatePresalePortImpl implements OrderCreatePresalePort {

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	private final GoodsPresaleStockService stockService;

	private final GoodsPresaleMemberGradeChecker memberGradeChecker;

	private final PresaleLimitReservationPort limitReservationPort;

	private final ItemsRepository itemsRepository;

	private final OperatorCartCompanyProductModelReader productModelReader;

	private final DistributorItemsRepository distributorItemsRepository;

	private final ObjectMapper objectMapper;

	public OrderCreatePresalePortImpl(
			GoodsPresaleConfigRepository presaleConfigRepository,
			GoodsPresaleStockService stockService,
			GoodsPresaleMemberGradeChecker memberGradeChecker,
			PresaleLimitReservationPort limitReservationPort,
			ItemsRepository itemsRepository,
			OperatorCartCompanyProductModelReader productModelReader,
			DistributorItemsRepository distributorItemsRepository,
			ObjectMapper objectMapper) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.stockService = stockService;
		this.memberGradeChecker = memberGradeChecker;
		this.limitReservationPort = limitReservationPort;
		this.itemsRepository = itemsRepository;
		this.productModelReader = productModelReader;
		this.distributorItemsRepository = distributorItemsRepository;
		this.objectMapper = objectMapper;
	}

	@Override
	public PresaleOrderContext preparePresaleOrder(PresaleOrderPrepareParams params) {
		validateQty(params.qtyByItemId());
		GoodsPresaleConfig config = requireActiveConfig(params.companyId(), params.goodsId());
		int now = (int) Instant.now().getEpochSecond();

		Long windowStart;
		Long windowEnd;
		if ("deposit".equals(config.getPresaleType())) {
			windowStart = config.getDepositStart() == null ? null : config.getDepositStart().longValue();
			windowEnd = config.getDepositEnd() == null ? null : config.getDepositEnd().longValue();
		} else {
			windowStart = config.getFullStart() == null ? null : config.getFullStart().longValue();
			windowEnd = config.getFullEnd() == null ? null : config.getFullEnd().longValue();
		}
		checkWindow(now, windowStart, windowEnd);

		Integer limitRemain = checkMemberAndLimit(config, params);

		Map<Long, Integer> itemPrices =
				loadItemPrices(params.companyId(), params.goodsId(), params.qtyByItemId().keySet(), params.distributorId());
		int itemTotalFee = 0;
		for (Map.Entry<Long, Integer> e : params.qtyByItemId().entrySet()) {
			itemTotalFee += itemPrices.get(e.getKey()) * e.getValue();
		}
		if (itemTotalFee <= 0) {
			throw new ResourceException("预售商品金额异常");
		}

		// AC-004：多 SKU 顺序扣减，部分失败回滚已扣部分
		decreaseStocksWithRollback(params.qtyByItemId());

		int depositAmount = 0;
		int tailAmount = 0;
		Integer tailPayDeadline = null;
		if ("deposit".equals(config.getPresaleType())) {
			depositAmount = "amount".equals(config.getDepositMode())
					? config.getDepositAmount()
					: (int) Math.floor((long) itemTotalFee * config.getDepositRatio() / 100.0);
			if (depositAmount < 1) {
				depositAmount = 1;
			}
			if (depositAmount >= itemTotalFee) {
				releaseStocks(List.copyOf(params.qtyByItemId().entrySet()));
				throw new ResourceException("定金金额必须小于商品金额");
			}
			tailAmount = itemTotalFee - depositAmount;
			tailPayDeadline = config.getTailEnd();
		}

		String snapshotJson = buildSnapshot(config, params, itemPrices, itemTotalFee, depositAmount, tailAmount, limitRemain);

		if (Boolean.TRUE.equals(config.getLimitEnabled())) {
			long orderId = parseOrderId(params.idempotentKey());
			if (orderId <= 0) {
				releaseStocks(List.copyOf(params.qtyByItemId().entrySet()));
				throw new ResourceException("预售限购占坑缺少订单号");
			}
			int requested =
					params.qtyByItemId().values().stream().mapToInt(Integer::intValue).sum();
			limitReservationPort.reserve(
					params.companyId(), params.userId(), params.goodsId(), orderId, requested);
		}

		return new PresaleOrderContext(
				params.companyId(),
				params.userId(),
				params.goodsId(),
				config.getPresaleType(),
				itemTotalFee,
				depositAmount,
				tailAmount,
				itemTotalFee,
				tailPayDeadline,
				windowStart,
				windowEnd,
				snapshotJson,
				params.idempotentKey(),
				Map.copyOf(params.qtyByItemId()),
				limitRemain,
				true,
				List.of());
	}

	private void validateQty(Map<Long, Integer> qtyByItemId) {
		if (qtyByItemId == null || qtyByItemId.isEmpty()) {
			throw new ResourceException("购买数量不能为空");
		}
		for (Map.Entry<Long, Integer> e : qtyByItemId.entrySet()) {
			if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0) {
				throw new ResourceException("购买数量不合法");
			}
		}
	}

	private GoodsPresaleConfig requireActiveConfig(long companyId, long goodsId) {
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		if (config == null || !Boolean.TRUE.equals(config.getEnabled()) || "ended".equals(config.getEndStatus())
				|| "failed".equals(config.getEndStatus())) {
			throw new ResourceException("商品未开启预售");
		}
		return config;
	}

	/** AC-005：窗口未开启返回开始时间；已截止拒单。 */
	private void checkWindow(int now, Long windowStart, Long windowEnd) {
		if (windowStart == null || windowEnd == null) {
			throw new ResourceException("预售支付窗口未配置");
		}
		if (now < windowStart) {
			throw new ResourceException("预售支付窗口未开始，开始时间 epoch=" + windowStart);
		}
		if (now > windowEnd) {
			throw new ResourceException("预售支付窗口已截止");
		}
	}

	private Integer checkMemberAndLimit(GoodsPresaleConfig config, PresaleOrderPrepareParams params) {
		if (Boolean.TRUE.equals(config.getSpecialUserOnly())) {
			List<Long> gradeIds = parseGradeIds(config.getGradeIds());
			if (!memberGradeChecker.userInGrades(config.getCompanyId(), params.userId(), gradeIds)) {
				throw new ResourceException("该商品仅限指定会员等级购买");
			}
		}
		if (!Boolean.TRUE.equals(config.getLimitEnabled())) {
			return null;
		}
		Integer limitNum = config.getLimitNum();
		if (limitNum == null || limitNum < 1) {
			throw new ResourceException("限购配置异常");
		}
		int requested = params.qtyByItemId().values().stream().mapToInt(Integer::intValue).sum();
		limitReservationPort.ensureWithinLimit(
				params.companyId(), params.userId(), params.goodsId(), limitNum, requested);
		long used =
				limitReservationPort.sumActiveQty(
						params.companyId(), params.userId(), params.goodsId());
		return limitNum - (int) used - requested;
	}

	private static long parseOrderId(String raw) {
		if (raw == null || raw.isBlank()) {
			return 0L;
		}
		try {
			return Long.parseLong(raw.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private List<Long> parseGradeIds(String gradeIdsJson) {
		if (gradeIdsJson == null || gradeIdsJson.isBlank()) {
			return List.of();
		}
		try {
			return objectMapper.readValue(gradeIdsJson, objectMapper.getTypeFactory().constructCollectionType(List.class, Long.class));
		} catch (Exception e) {
			return List.of();
		}
	}

	private Map<Long, Integer> loadItemPrices(long companyId, long goodsId, java.util.Set<Long> itemIds, long distributorId) {
		List<Items> items = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		boolean storePrice = distributorId > 0 && "standard".equals(productModelReader.getProductModel(companyId));
		Map<Long, Integer> prices = new HashMap<>();
		for (Items it : items) {
			if (it.getItemId() == null) {
				continue;
			}
			int price = it.getPrice() == null ? 0 : Math.max(0, it.getPrice());
			if (storePrice) {
				price = distributorItemsRepository
						.findByDistributorIdAndCompanyIdAndItemId(distributorId, companyId, it.getItemId())
						.map(DistributorItems::getPrice)
						.filter(p -> p != null && p > 0)
						.map(Long::intValue)
						.orElse(price);
			}
			if (price > 0) {
				prices.put(it.getItemId(), price);
			}
		}
		for (Long itemId : itemIds) {
			if (!prices.containsKey(itemId)) {
				throw new ResourceException("预售 SKU 不存在或价格异常");
			}
		}
		return prices;
	}

	private void decreaseStocksWithRollback(Map<Long, Integer> qtyByItemId) {
		List<Map.Entry<Long, Integer>> done = new ArrayList<>();
		for (Map.Entry<Long, Integer> e : qtyByItemId.entrySet()) {
			if (stockService.tryDecrease(e.getKey(), e.getValue())) {
				done.add(e);
				continue;
			}
			releaseStocks(done);
			throw new ResourceException("预售库存不足");
		}
	}

	private void releaseStocks(List<Map.Entry<Long, Integer>> qtyEntries) {
		for (Map.Entry<Long, Integer> e : qtyEntries) {
			stockService.release(e.getKey(), e.getValue());
		}
	}

	private String buildSnapshot(
			GoodsPresaleConfig config,
			PresaleOrderPrepareParams params,
			Map<Long, Integer> itemPrices,
			int itemTotalFee,
			int depositAmount,
			int tailAmount,
			Integer limitRemain) {
		try {
			Map<String, Object> snapshot = new LinkedHashMap<>();
			snapshot.put("goods_id", params.goodsId());
			snapshot.put("presale_type", config.getPresaleType());
			snapshot.put("deposit_mode", config.getDepositMode());
			snapshot.put("deposit_ratio", config.getDepositRatio());
			snapshot.put("deposit_amount", config.getDepositAmount());
			snapshot.put("deposit_refundable", config.getDepositRefundable());
			snapshot.put("deposit_start", config.getDepositStart());
			snapshot.put("deposit_end", config.getDepositEnd());
			snapshot.put("tail_start", config.getTailStart());
			snapshot.put("tail_end", config.getTailEnd());
			snapshot.put("full_start", config.getFullStart());
			snapshot.put("full_end", config.getFullEnd());
			snapshot.put("ship_rule", config.getShipRule());
			snapshot.put("ship_date", config.getShipDate());
			snapshot.put("ship_days", config.getShipDays());
			snapshot.put("limit_enabled", config.getLimitEnabled());
			snapshot.put("limit_num", config.getLimitNum());
			snapshot.put("limit_remain", limitRemain);
			snapshot.put("end_action", config.getEndAction());
			snapshot.put("items", params.qtyByItemId().entrySet().stream()
					.map(e -> Map.of("item_id", e.getKey(), "qty", e.getValue(), "price", itemPrices.get(e.getKey())))
					.toList());
			snapshot.put("amounts", Map.of(
					"item_total_fee", itemTotalFee,
					"deposit_amount", depositAmount,
					"tail_amount", tailAmount,
					"note", "优惠/积分/储值拆分由 10824 增量写入节点与快照（基准=优惠前原价）"));
			snapshot.put("idempotent_key", params.idempotentKey());
			return objectMapper.writeValueAsString(snapshot);
		} catch (Exception e) {
			throw new ResourceException("预售快照生成失败");
		}
	}
}
