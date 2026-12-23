package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理端商品详情预售回显（ECX-10653）：与商品保存报文同形（S1）。
 *
 * <p>多规格：{@code spec_items[].presale_stock}；单规格：{@code presale.presale_stock}。
 * {@code presale} 仅含配置字段，不含 C 端购买态与嵌套 spec_items。
 */
@Service
public class GoodsPresaleAdminDetailEnricher {

	private final GoodsPresaleConfigRepository presaleConfigRepository;
	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;
	private final ObjectMapper objectMapper;
	private final GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver;

	public GoodsPresaleAdminDetailEnricher(
			GoodsPresaleConfigRepository presaleConfigRepository,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			ObjectMapper objectMapper,
			GoodsPresaleConfigGoodsIdResolver goodsPresaleConfigGoodsIdResolver) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.objectMapper = objectMapper;
		this.goodsPresaleConfigGoodsIdResolver = goodsPresaleConfigGoodsIdResolver;
	}

	public void applyToAdminDetail(long companyId, Map<String, Object> detail) {
		if (detail == null || detail.isEmpty()) {
			return;
		}
		List<Long> lookupIds = goodsPresaleConfigGoodsIdResolver.lookupCandidates(companyId, List.of(detail)).get(0);
		if (lookupIds.isEmpty()) {
			return;
		}
		GoodsPresaleConfig config = findFirstPresaleConfig(companyId, lookupIds);
		long platformGoodsId = toLong(detail.get("goods_id"));
		long configGoodsId = config != null && config.getGoodsId() != null && config.getGoodsId() > 0
				? config.getGoodsId()
				: 0L;
		long stockGoodsId = platformGoodsId > 0 ? platformGoodsId : (configGoodsId > 0 ? configGoodsId : lookupIds.get(0));
		Map<String, Object> presale = configToSaveShape(config);
		detail.put("presale", presale);
		detail.put("member_level_options", List.of());

		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, stockGoodsId, false);
		Map<Long, Integer> stockByItemId = new LinkedHashMap<>();
		Map<Long, Integer> frozenByItemId = new LinkedHashMap<>();
		for (Items sku : skus) {
			int stock = sku.getPresaleStock() == null ? 0 : sku.getPresaleStock();
			int frozen = sku.getPresaleStockFrozen() == null ? 0 : sku.getPresaleStockFrozen();
			stockByItemId.put(sku.getItemId(), stock);
			frozenByItemId.put(sku.getItemId(), frozen);
		}
		mergeSupplierPresaleStocks(companyId, detail, stockByItemId, frozenByItemId);
		boolean multiSpec = isMultiSpec(detail.get("nospec"));
		if (multiSpec) {
			mergePresaleStockIntoSpecItems(detail, stockByItemId, frozenByItemId);
		} else if (!skus.isEmpty()) {
			long skuId = skus.get(0).getItemId();
			presale.put("presale_stock", stockByItemId.getOrDefault(skuId, 0));
			presale.put("presale_stock_frozen", frozenByItemId.getOrDefault(skuId, 0));
		} else if (stockByItemId.size() == 1) {
			presale.put("presale_stock", stockByItemId.values().iterator().next());
			presale.put(
					"presale_stock_frozen",
					frozenByItemId.isEmpty() ? 0 : frozenByItemId.values().iterator().next());
		}
	}

	/** 供应商编辑态或商品池供应商副本：平台 SKU 无预售库存时回落 supplier_items（ECX-11603）。 */
	private void mergeSupplierPresaleStocks(
			long companyId,
			Map<String, Object> detail,
			Map<Long, Integer> stockByItemId,
			Map<Long, Integer> frozenByItemId) {
		if (!isSupplierSideDetail(detail)) {
			return;
		}
		boolean supplierNativeSkuIds = "supplier_goods".equals(String.valueOf(detail.get("data_source")));
		Object raw = detail.get("spec_items");
		if (!(raw instanceof List<?> list) || list.isEmpty()) {
			long itemId = toLong(detail.get("item_id"));
			if (itemId > 0) {
				if (supplierNativeSkuIds) {
					putSupplierPresaleStock(companyId, itemId, stockByItemId, frozenByItemId);
				} else {
					fillPlatformPresaleStockFromSupplier(companyId, itemId, stockByItemId, frozenByItemId);
				}
			}
			return;
		}
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> rowMap)) {
				continue;
			}
			long rowItemId = toLong(rowMap.get("item_id"));
			if (rowItemId <= 0) {
				continue;
			}
			if (supplierNativeSkuIds) {
				putSupplierPresaleStock(companyId, rowItemId, stockByItemId, frozenByItemId);
			} else {
				fillPlatformPresaleStockFromSupplier(companyId, rowItemId, stockByItemId, frozenByItemId);
			}
		}
	}

	private void fillPlatformPresaleStockFromSupplier(
			long companyId,
			long platformItemId,
			Map<Long, Integer> stockByItemId,
			Map<Long, Integer> frozenByItemId) {
		int existing = stockByItemId.getOrDefault(platformItemId, 0);
		if (existing > 0) {
			return;
		}
		Items platformSku = itemsRepository.findByItemId(platformItemId);
		if (platformSku == null || platformSku.getSupplierItemId() == null || platformSku.getSupplierItemId() <= 0) {
			return;
		}
		SupplierItems supplierSku =
				supplierItemsRepository.getByItemIdAndCompany(platformSku.getSupplierItemId().longValue(), companyId);
		if (supplierSku != null && supplierSku.getPresaleStock() != null) {
			stockByItemId.put(platformItemId, supplierSku.getPresaleStock());
			frozenByItemId.put(
					platformItemId,
					supplierSku.getPresaleStockFrozen() == null ? 0 : supplierSku.getPresaleStockFrozen());
		}
	}

	private void putSupplierPresaleStock(
			long companyId,
			long supplierItemId,
			Map<Long, Integer> stockByItemId,
			Map<Long, Integer> frozenByItemId) {
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (row != null && row.getPresaleStock() != null) {
			stockByItemId.put(supplierItemId, row.getPresaleStock());
			frozenByItemId.put(
					supplierItemId, row.getPresaleStockFrozen() == null ? 0 : row.getPresaleStockFrozen());
		}
	}

	Map<String, Object> configToSaveShape(GoodsPresaleConfig config) {
		Map<String, Object> m = new LinkedHashMap<>();
		if (config == null) {
			m.put(GoodsPresaleConfigKeys.ENABLED, false);
			return m;
		}
		m.put(GoodsPresaleConfigKeys.ENABLED, Boolean.TRUE.equals(config.getEnabled()));
		putIfNotNull(m, GoodsPresaleConfigKeys.PRESALE_TYPE, config.getPresaleType());
		putIfNotNull(m, GoodsPresaleConfigKeys.DEPOSIT_MODE, config.getDepositMode());
		putIfNotNull(m, GoodsPresaleConfigKeys.DEPOSIT_RATIO, config.getDepositRatio());
		putIfNotNull(m, GoodsPresaleConfigKeys.DEPOSIT_AMOUNT, config.getDepositAmount());
		m.put(GoodsPresaleConfigKeys.DEPOSIT_REFUNDABLE, Boolean.TRUE.equals(config.getDepositRefundable()));
		putIfNotNull(m, GoodsPresaleConfigKeys.DEPOSIT_START, config.getDepositStart());
		putIfNotNull(m, GoodsPresaleConfigKeys.DEPOSIT_END, config.getDepositEnd());
		putIfNotNull(m, GoodsPresaleConfigKeys.TAIL_START, config.getTailStart());
		putIfNotNull(m, GoodsPresaleConfigKeys.TAIL_END, config.getTailEnd());
		putIfNotNull(m, GoodsPresaleConfigKeys.FULL_START, config.getFullStart());
		putIfNotNull(m, GoodsPresaleConfigKeys.FULL_END, config.getFullEnd());
		putIfNotNull(m, GoodsPresaleConfigKeys.SHIP_RULE, config.getShipRule());
		putIfNotNull(m, GoodsPresaleConfigKeys.SHIP_DATE, config.getShipDate());
		putIfNotNull(m, GoodsPresaleConfigKeys.SHIP_DAYS, config.getShipDays());
		m.put(GoodsPresaleConfigKeys.LIMIT_ENABLED, Boolean.TRUE.equals(config.getLimitEnabled()));
		putIfNotNull(m, GoodsPresaleConfigKeys.LIMIT_NUM, config.getLimitNum());
		m.put(GoodsPresaleConfigKeys.SPECIAL_USER_ONLY, Boolean.TRUE.equals(config.getSpecialUserOnly()));
		m.put(GoodsPresaleConfigKeys.GRADE_IDS, parseGradeIds(config.getGradeIds()));
		putIfNotNull(m, GoodsPresaleConfigKeys.END_ACTION, config.getEndAction());
		putIfNotNull(m, "end_status", config.getEndStatus());
		return m;
	}

	private void mergePresaleStockIntoSpecItems(
			Map<String, Object> detail,
			Map<Long, Integer> stockByItemId,
			Map<Long, Integer> frozenByItemId) {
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
			row.put("presale_stock", stockByItemId.getOrDefault(itemId, 0));
			row.put("presale_stock_frozen", frozenByItemId.getOrDefault(itemId, 0));
		}
	}

	private List<Long> parseGradeIds(String gradeIdsJson) {
		if (!StringUtils.hasText(gradeIdsJson)) {
			return List.of();
		}
		try {
			return objectMapper.readValue(gradeIdsJson.trim(), new TypeReference<List<Long>>() {});
		} catch (Exception e) {
			return List.of();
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

	private static void putIfNotNull(Map<String, Object> target, String key, Object value) {
		if (value != null) {
			target.put(key, value);
		}
	}

	private static boolean isSupplierSideDetail(Map<String, Object> detail) {
		if ("supplier_goods".equals(String.valueOf(detail.get("data_source")))) {
			return true;
		}
		if (toLongStatic(detail.get("supplier_item_id")) > 0) {
			return true;
		}
		return "supplier".equalsIgnoreCase(String.valueOf(detail.get("item_holder")));
	}

	private GoodsPresaleConfig findFirstPresaleConfig(long companyId, List<Long> goodsIds) {
		for (Long goodsId : goodsIds) {
			if (goodsId == null || goodsId <= 0) {
				continue;
			}
			GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
			if (config != null) {
				return config;
			}
		}
		return null;
	}

	private static long toLongStatic(Object raw) {
		return toLong(raw);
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
