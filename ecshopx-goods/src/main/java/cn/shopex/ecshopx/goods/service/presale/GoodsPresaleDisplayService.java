package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.orders.service.normal.create.PresaleNodeMath;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 预售展示数据服务（ECX-10967 / F-100/101/105/205，v0.5.1 单扣口径）。
 *
 * <p>商品列表（F-100）：预售标识 + 方式 + 支付窗口 + 预售库存合计；
 * 商品详情（F-101/205）：多规格将 {@code presale_stock}、应付拆分等并入根 {@code spec_items[]}；
 * 单规格写入 {@code presale.presale_stock}（与后管同形，不含 {@code presale.spec_items}）；
 * 可按购买数量计算 SKU 可售状态；普通 {@code store} 不参与预售可售判定；
 * 规则说明（F-105）：定金可退/不可退说明、预计发货规则。
 * 应付拆分（F-101，与结算预览 {@code presale_*_fee} 同源 {@link PresaleNodeMath}，无营销优惠）；
 * 商品详情按当前 SKU 价、列表卡片取 SKU 最低价（分）；{@code standard} 云店且带 {@code distributor_id} 时用已合并门店价。
 * 预售不享受会员价：挂载 {@code is_presale=true} 时清除 {@code member_price} 等展示字段，与创单拆分口径一致。
 * 订单创建后历史规则由订单快照返回，本服务只输出当前配置。
 */
@Service
public class GoodsPresaleDisplayService {

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	private final ItemsRepository itemsRepository;

	private final SupplierItemsRepository supplierItemsRepository;

	private final OperatorCartCompanyProductModelReader productModelReader;
	private final PresaleSkuStockResolver presaleSkuStockResolver;

	public GoodsPresaleDisplayService(
			GoodsPresaleConfigRepository presaleConfigRepository,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			OperatorCartCompanyProductModelReader productModelReader,
			PresaleSkuStockResolver presaleSkuStockResolver) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.productModelReader = productModelReader;
		this.presaleSkuStockResolver = presaleSkuStockResolver;
	}

	/** 商品列表展示数据（F-100）：仅返回进行中预售的商品，非预售商品不在结果中。 */
	public List<Map<String, Object>> displayForGoodsList(long companyId, Collection<Long> goodsIds, int now) {
		List<Map<String, Object>> result = new ArrayList<>();
		for (Long goodsId : goodsIds) {
			GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
			if (!isActive(config, now)) {
				continue;
			}
			Map<String, Object> view = baseView(config, now);
			List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
			long stockTotal = sumPresaleStock(companyId, skus);
			long availableTotal = sumPresaleAvailable(companyId, skus);
			view.put("presale_stock_total", stockTotal);
			view.put("presale_stock_frozen_total", sumPresaleFrozen(companyId, skus));
			putPresalePayableFields(view, config, listCardPriceFen(skus));
			boolean inWindow = "in_progress".equals(view.get("presale_status"));
			view.put("buyable", inWindow && availableTotal > 0);
			if (!inWindow) {
				view.put("buyable_reason", now < ((Number) view.get("presale_sale_start")).longValue()
						? "未到支付时间" : "预售已结束");
			} else if (availableTotal <= 0) {
				view.put("buyable_reason", "预售库存不足");
			}
			result.add(view);
		}
		return result;
	}

	/**
	 * 商品详情展示数据（F-101/105/205）。
	 *
	 * @param qtyByItemId 本次购买数量（可空）；提供时计算每 SKU 可售状态
	 */
	public Map<String, Object> displayForGoods(long companyId, long goodsId, int now, Map<Long, Integer> qtyByItemId) {
		return displayForGoods(companyId, goodsId, now, qtyByItemId, null);
	}

	/**
	 * @param anchorItemId 详情当前 SKU（可空）；为空时取默认 SKU 或最低价 SKU
	 */
	public Map<String, Object> displayForGoods(
			long companyId, long goodsId, int now, Map<Long, Integer> qtyByItemId, Long anchorItemId) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		return buildPresaleView(companyId, goodsId, now, anchorItemId, skus);
	}

	/** F-100 单行（含非预售 {@code is_presale:false}）。 */
	public Map<String, Object> displayForGoodsListRow(long companyId, long goodsId, int now) {
		if (goodsId <= 0) {
			return Map.of("is_presale", false);
		}
		for (Map<String, Object> row : displayForGoodsList(companyId, List.of(goodsId), now)) {
			return row;
		}
		return Map.of("is_presale", false);
	}

	/**
	 * C 端列表行嵌入 {@code presale}，并冗余顶层 {@code is_presale} 等卡片字段。
	 *
	 * @param goodsIdResolver {@code (companyId, row) -> goodsId}
	 */
	public void applyPresaleToListRows(
			long companyId,
			List<Map<String, Object>> rows,
			int now,
			BiFunction<Long, Map<String, Object>, Long> goodsIdResolver) {
		if (rows == null || rows.isEmpty()) {
			return;
		}
		for (Map<String, Object> row : rows) {
			long goodsId = goodsIdResolver.apply(companyId, row);
			Map<String, Object> presale = displayForGoodsListRow(companyId, goodsId, now);
			row.put("presale", presale);
			row.put("is_presale", presale.getOrDefault("is_presale", false));
			if (Boolean.TRUE.equals(presale.get("is_presale"))) {
				row.put("presale_type", presale.get("presale_type"));
				row.put("presale_status", presale.get("presale_status"));
				clearInapplicableMemberPriceFields(row);
				refreshPresalePayableForStoreListRow(companyId, goodsId, row, presale);
			}
		}
	}

	/** C 端详情根节点嵌入 {@code presale}（F-101/205）。 */
	public void applyPresaleToDetail(long companyId, long goodsId, int now, Map<String, Object> detail) {
		if (detail == null) {
			return;
		}
		long gid = goodsId > 0 ? goodsId : 0L;
		if (gid <= 0) {
			detail.put("presale", Map.of("is_presale", false));
			return;
		}
		long anchorItemId = toLong(detail.get("item_id"));
		Long anchor = anchorItemId > 0 ? anchorItemId : null;
		List<Items> skus = loadSkusForGoods(companyId, gid, detail);
		Map<String, Object> presale = buildPresaleView(companyId, gid, now, anchor, skus);
		detail.put("presale", presale);
		if (!Boolean.TRUE.equals(presale.get("is_presale"))) {
			return;
		}
		clearInapplicableMemberPriceFields(detail);
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, gid);
		long distributorId = toLong(detail.get("distributor_id"));
		if (isMultiSpec(detail.get("nospec"))) {
			mergePresaleFieldsIntoDetailSpecItems(companyId, detail, skus, config, null);
			presale.put("presale_stock_total", sumPresaleStock(companyId, skus));
			presale.put("presale_stock_frozen_total", sumPresaleFrozen(companyId, skus));
		} else {
			resolveAnchorSku(skus, anchor)
					.ifPresent(
							sku -> {
								presale.put("presale_stock", resolvePresaleStock(companyId, sku));
								presale.put(
										"presale_stock_frozen",
										presaleSkuStockResolver.resolveFrozen(companyId, sku));
							});
		}
		refreshPresalePayableForDetailRoot(companyId, distributorId, detail, presale, config, skus, anchor);
	}

	private Map<String, Object> buildPresaleView(
			long companyId, long goodsId, int now, Long anchorItemId, List<Items> skus) {
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		Map<String, Object> view = baseView(config, now);
		if (Boolean.TRUE.equals(view.get("is_presale"))) {
			long availableTotal = sumPresaleAvailable(companyId, skus);
			boolean inWindow = "in_progress".equals(view.get("presale_status"));
			view.put("buyable", inWindow && availableTotal > 0);
			if (!inWindow) {
				view.put("buyable_reason", now < ((Number) view.get("presale_sale_start")).longValue()
						? "未到支付时间" : "预售已结束");
			} else if (availableTotal <= 0) {
				view.put("buyable_reason", "预售库存不足");
			}
			resolveAnchorSku(skus, anchorItemId)
					.ifPresent(anchor -> putPresalePayableFields(view, config, priceFen(anchor)));
		}
		return view;
	}

	/**
	 * 平台 SKU 为主；供应商商品在 items.presale_stock 未同步时回落 supplier_items（与后管 ECX-11603 一致）。
	 */
	private int resolvePresaleStock(long companyId, Items sku) {
		return presaleSkuStockResolver.resolve(companyId, sku);
	}

	private long sumPresaleStock(long companyId, List<Items> skus) {
		if (skus == null || skus.isEmpty()) {
			return 0L;
		}
		long total = 0L;
		for (Items sku : skus) {
			total += resolvePresaleStock(companyId, sku);
		}
		return total;
	}

	private long sumPresaleFrozen(long companyId, List<Items> skus) {
		if (skus == null || skus.isEmpty()) {
			return 0L;
		}
		long total = 0L;
		for (Items sku : skus) {
			total += presaleSkuStockResolver.resolveFrozen(companyId, sku);
		}
		return total;
	}

	private long sumPresaleAvailable(long companyId, List<Items> skus) {
		if (skus == null || skus.isEmpty()) {
			return 0L;
		}
		long total = 0L;
		for (Items sku : skus) {
			total += presaleSkuStockResolver.resolveAvailable(companyId, sku);
		}
		return total;
	}

	/** goods 维度查无 SKU 时，按详情 spec_items / 锚点 item_id 逐个加载平台 SKU。 */
	private List<Items> loadSkusForGoods(long companyId, long goodsId, Map<String, Object> detail) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		if (!skus.isEmpty() || detail == null) {
			return skus;
		}
		return loadSkusFromDetailSpecItems(companyId, detail);
	}

	private List<Items> loadSkusFromDetailSpecItems(long companyId, Map<String, Object> detail) {
		Object raw = detail.get("spec_items");
		if (raw instanceof List<?> list && !list.isEmpty()) {
			List<Items> out = new ArrayList<>();
			for (Object o : list) {
				if (!(o instanceof Map<?, ?> rowMap)) {
					continue;
				}
				long itemId = toLong(rowMap.get("item_id"));
				if (itemId <= 0) {
					continue;
				}
				Items it = itemsRepository.getByItemIdAndCompany(itemId, companyId);
				if (it != null) {
					out.add(it);
				}
			}
			return out;
		}
		long itemId = toLong(detail.get("item_id"));
		if (itemId > 0) {
			Items it = itemsRepository.getByItemIdAndCompany(itemId, companyId);
			return it != null ? List.of(it) : List.of();
		}
		return List.of();
	}

	/**
	 * 预售不享受会员价：去掉当前档会员价与 VIP 引导价字段，避免 C 端误当作应付价。
	 * 保留 {@code member_grade_name}（非价格承诺）。
	 */
	static void clearInapplicableMemberPriceFields(Map<String, Object> target) {
		if (target == null || target.isEmpty()) {
			return;
		}
		target.remove("member_price");
		target.remove("member_discount");
		target.remove("vip_price");
		target.remove("svip_price");
		Object raw = target.get("spec_items");
		if (!(raw instanceof List<?> list)) {
			return;
		}
		for (Object o : list) {
			if (o instanceof Map<?, ?> rowMap) {
				@SuppressWarnings("unchecked")
				Map<String, Object> row = (Map<String, Object>) rowMap;
				clearInapplicableMemberPriceFields(row);
			}
		}
	}

	/**
	 * 多规格：按 {@code item_id} 将预售库存/应付等字段合并进详情根 {@code spec_items[]}（不修改 {@code store}）。
	 */
	void mergePresaleFieldsIntoDetailSpecItems(
			long companyId,
			Map<String, Object> detail,
			List<Items> skus,
			GoodsPresaleConfig config,
			Map<Long, Integer> qtyByItemId) {
		if (detail == null || config == null || skus == null || skus.isEmpty()) {
			return;
		}
		Map<Long, Items> byItemId = new LinkedHashMap<>();
		for (Items sku : skus) {
			if (sku.getItemId() != null) {
				byItemId.put(sku.getItemId(), sku);
			}
		}
		Object raw = detail.get("spec_items");
		if (!(raw instanceof List<?> list)) {
			return;
		}
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> rowMap)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> row = (Map<String, Object>) rowMap;
			long itemId = toLong(row.get("item_id"));
			Items sku = byItemId.get(itemId);
			if (sku == null && itemId > 0) {
				sku = itemsRepository.getByItemIdAndCompany(itemId, companyId);
			}
			if (sku == null) {
				continue;
			}
			long distributorId = toLong(detail.get("distributor_id"));
			putSkuPresaleFields(row, config, sku, qtyByItemId, companyId, distributorId);
		}
	}

	private void putSkuPresaleFields(
			Map<String, Object> target,
			GoodsPresaleConfig config,
			Items sku,
			Map<Long, Integer> qtyByItemId,
			long companyId,
			long distributorId) {
		int stock = resolvePresaleStock(companyId, sku);
		int available = presaleSkuStockResolver.resolveAvailable(companyId, sku);
		target.put("presale_stock", stock);
		target.put("presale_stock_frozen", presaleSkuStockResolver.resolveFrozen(companyId, sku));
		int mergedPrice = toInt(target.get("price"));
		putPresalePayableFields(target, config, resolvePresalePriceFen(companyId, sku, distributorId, mergedPrice));
		if (qtyByItemId != null && qtyByItemId.containsKey(sku.getItemId())) {
			int qty = qtyByItemId.get(sku.getItemId());
			target.put("purchasable", available >= qty);
			target.put("purchasable_qty", Math.min(qty, available));
			if (available < qty) {
				target.put("reason", "预售库存不足");
			}
		}
	}

	private static boolean isMultiSpec(Object nospec) {
		if (nospec instanceof Boolean b) {
			return !b;
		}
		if (nospec != null) {
			String s = nospec.toString().trim();
			if ("true".equalsIgnoreCase(s) || "1".equals(s)) {
				return false;
			}
			if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
				return true;
			}
		}
		return false;
	}

	private Map<String, Object> baseView(GoodsPresaleConfig config, int now) {
		Map<String, Object> view = new LinkedHashMap<>();
		boolean active = isActive(config, now);
		view.put("is_presale", active);
		if (!active) {
			return view;
		}
		boolean deposit = "deposit".equals(config.getPresaleType());
		view.put("presale_type", config.getPresaleType());
		view.put("window_start", deposit ? config.getDepositStart() : config.getFullStart());
		view.put("window_end", deposit ? config.getDepositEnd() : config.getFullEnd());
		// 契约 PresaleListCard/PresaleDetail 派生字段（v2.0.0 对齐）
		Integer wsRaw = deposit ? config.getDepositStart() : config.getFullStart();
		Integer weRaw = deposit ? config.getDepositEnd() : config.getFullEnd();
		long ws = wsRaw == null ? 0L : wsRaw.longValue();
		long we = weRaw == null ? Long.MAX_VALUE : weRaw.longValue();
			String presaleStatus = now < ws ? "not_started" : (now > we ? "ended" : "in_progress");
			view.put("presale_status", presaleStatus);
			view.put("presale_sale_start", ws);
			view.put("presale_end", we);
			if ("not_started".equals(presaleStatus)) {
				Map<String, Object> subscribeNotice = new LinkedHashMap<>();
				subscribeNotice.put("source_type", "presale");
				subscribeNotice.put("tip", "开售温馨提示：您预约的商品即将发售～～");
				view.put("subscribe_notice", subscribeNotice);
			}
		view.put("enabled", Boolean.TRUE.equals(config.getEnabled()));
		view.put("deposit_refundable", Boolean.TRUE.equals(config.getDepositRefundable()));
		view.put("special_user_only", Boolean.TRUE.equals(config.getSpecialUserOnly()));
		view.put("grade_ids", config.getGradeIds());
		view.put("end_action", config.getEndAction());
		if (deposit) {
			view.put("deposit_mode", config.getDepositMode());
			view.put("deposit_ratio", config.getDepositRatio());
			view.put("deposit_amount", config.getDepositAmount());
			view.put("deposit_start", config.getDepositStart());
			view.put("deposit_end", config.getDepositEnd());
			view.put("tail_start", config.getTailStart());
			view.put("tail_end", config.getTailEnd());
		}
		view.put("ship_rule", config.getShipRule());
		view.put("ship_date", config.getShipDate());
		view.put("ship_days", config.getShipDays());
		view.put("limit_enabled", config.getLimitEnabled());
		view.put("limit_num", config.getLimitNum());
		// F-105 规则及退款说明
		view.put("refund_note", deposit && Boolean.TRUE.equals(config.getDepositRefundable())
				? "定金可退：未进入付尾款期前取消可退定金"
				: "定金不可退：未进入付尾款期前取消可退定金，进入付尾款期后不退");
		return view;
	}

		/**
		 * 展示寿命：开关开、未 ended，且未过生命周期截止。
		 * 定金预售生命周期到 {@code tail_end}（缺省退回 {@code deposit_end}）；全款到 {@code full_end}。
		 * 可买窗口仍由 {@link #baseView} 的定金/全款支付窗决定（定金已过 → status=ended、buyable=false）。
		 */
		private boolean isActive(GoodsPresaleConfig config, int now) {
			if (config == null || !Boolean.TRUE.equals(config.getEnabled()) || !"running".equals(config.getEndStatus())) {
				return false;
			}
			Integer end = displayLifecycleEnd(config);
			return end != null && end >= now;
		}

		/** 定金：tail_end（空则 deposit_end）；全款：full_end。 */
		private static Integer displayLifecycleEnd(GoodsPresaleConfig config) {
			if ("deposit".equals(config.getPresaleType())) {
				return config.getTailEnd() != null ? config.getTailEnd() : config.getDepositEnd();
			}
			return config.getFullEnd();
		}

	private static void putPresalePayableFields(Map<String, Object> target, GoodsPresaleConfig config, int itemFeeFen) {
		if (config == null) {
			return;
		}
		String presaleType = config.getPresaleType() == null ? "full" : config.getPresaleType();
		int[] payable = PresaleNodeMath.splitPayable(
				presaleType,
				Math.max(0, itemFeeFen),
				0,
				config.getDepositMode(),
				config.getDepositRatio(),
				config.getDepositAmount());
		target.put("presale_item_payable", payable[0]);
		if ("deposit".equals(presaleType)) {
			target.put("presale_deposit_fee", payable[1]);
			target.put("presale_tail_fee", payable[2]);
		}
	}

	private static int priceFen(Items sku) {
		return sku == null || sku.getPrice() == null ? 0 : Math.max(0, sku.getPrice());
	}

	/** 列表卡片：取最低销售价 SKU（分），与常见「¥X起」一致。 */
	private static int listCardPriceFen(List<Items> skus) {
		if (skus == null || skus.isEmpty()) {
			return 0;
		}
		return skus.stream().mapToInt(GoodsPresaleDisplayService::priceFen).filter(p -> p > 0).min().orElse(0);
	}

	private static Optional<Items> resolveAnchorSku(List<Items> skus, Long anchorItemId) {
		if (skus == null || skus.isEmpty()) {
			return Optional.empty();
		}
		if (anchorItemId != null && anchorItemId > 0) {
			for (Items sku : skus) {
				if (anchorItemId.equals(sku.getItemId())) {
					return Optional.of(sku);
				}
			}
		}
		for (Items sku : skus) {
			if (Boolean.TRUE.equals(sku.getIsDefault())) {
				return Optional.of(sku);
			}
		}
		return skus.stream().min((a, b) -> Integer.compare(priceFen(a), priceFen(b)));
	}

	private boolean useStorePresalePrice(long companyId, long distributorId) {
		return distributorId > 0 && "standard".equals(productModelReader.getProductModel(companyId));
	}

	private int resolvePresalePriceFen(long companyId, Items sku, long distributorId, int mergedPriceFen) {
		if (useStorePresalePrice(companyId, distributorId) && mergedPriceFen > 0) {
			return mergedPriceFen;
		}
		return priceFen(sku);
	}

	private void refreshPresalePayableForStoreListRow(
			long companyId, long goodsId, Map<String, Object> row, Map<String, Object> presale) {
		long distributorId = toLong(row.get("distributor_id"));
		int rowPrice = toInt(row.get("price"));
		if (!useStorePresalePrice(companyId, distributorId) || rowPrice <= 0) {
			return;
		}
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		putPresalePayableFields(presale, config, rowPrice);
	}

	private void refreshPresalePayableForDetailRoot(
			long companyId,
			long distributorId,
			Map<String, Object> detail,
			Map<String, Object> presale,
			GoodsPresaleConfig config,
			List<Items> skus,
			Long anchorItemId) {
		if (config == null || skus == null || skus.isEmpty()) {
			return;
		}
		resolveAnchorSku(skus, anchorItemId).ifPresent(sku -> {
			int merged = mergedPriceFenFromDetail(detail, sku.getItemId());
			putPresalePayableFields(
					presale, config, resolvePresalePriceFen(companyId, sku, distributorId, merged));
		});
	}

	private static int mergedPriceFenFromDetail(Map<String, Object> detail, long itemId) {
		if (detail == null) {
			return 0;
		}
		if (isMultiSpec(detail.get("nospec"))) {
			Object raw = detail.get("spec_items");
			if (raw instanceof List<?> list) {
				for (Object o : list) {
					if (!(o instanceof Map<?, ?> rowMap)) {
						continue;
					}
					if (toLong(rowMap.get("item_id")) == itemId) {
						return toInt(rowMap.get("price"));
					}
				}
			}
			return 0;
		}
		return toInt(detail.get("price"));
	}

	private static int toInt(Object raw) {
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw != null && StringUtils.hasText(raw.toString())) {
			try {
				return Integer.parseInt(raw.toString().trim());
			} catch (NumberFormatException ignored) {
				return 0;
			}
		}
		return 0;
	}

	private static long toLong(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw != null && StringUtils.hasText(raw.toString()) && raw.toString().trim().matches("\\d+")) {
			return Long.parseLong(raw.toString().trim());
		}
		return 0L;
	}
}
