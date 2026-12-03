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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

	public GoodsPresaleAdminDetailEnricher(
			GoodsPresaleConfigRepository presaleConfigRepository,
			ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository,
			ObjectMapper objectMapper) {
		this.presaleConfigRepository = presaleConfigRepository;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.objectMapper = objectMapper;
	}

	public void applyToAdminDetail(long companyId, Map<String, Object> detail) {
		if (detail == null || detail.isEmpty()) {
			return;
		}
		List<Long> lookupIds = presaleLookupCandidateGoodsIds(detail);
		if (lookupIds.isEmpty()) {
			return;
		}
		GoodsPresaleConfig config = findFirstPresaleConfig(companyId, lookupIds);
		long stockGoodsId = config != null && config.getGoodsId() != null && config.getGoodsId() > 0
				? config.getGoodsId()
				: lookupIds.get(0);
		Map<String, Object> presale = configToSaveShape(config);
		detail.put("presale", presale);
		detail.put("member_level_options", List.of());

		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, stockGoodsId, false);
		Map<Long, Integer> stockByItemId = new LinkedHashMap<>();
		for (Items sku : skus) {
			int stock = sku.getPresaleStock() == null ? 0 : sku.getPresaleStock();
			stockByItemId.put(sku.getItemId(), stock);
		}
		mergeSupplierPresaleStocks(companyId, detail, stockByItemId);
		boolean multiSpec = isMultiSpec(detail.get("nospec"));
		if (multiSpec) {
			mergePresaleStockIntoSpecItems(detail, stockByItemId);
		} else if (!skus.isEmpty()) {
			presale.put("presale_stock", stockByItemId.getOrDefault(skus.get(0).getItemId(), 0));
		} else if (stockByItemId.size() == 1) {
			presale.put("presale_stock", stockByItemId.values().iterator().next());
		}
	}

	/** 供应商详情 spec_items 使用 supplier_items.item_id，预售库存优先读 supplier_items。 */
	private void mergeSupplierPresaleStocks(long companyId, Map<String, Object> detail, Map<Long, Integer> stockByItemId) {
		if (!"supplier_goods".equals(String.valueOf(detail.get("data_source")))) {
			return;
		}
		Object raw = detail.get("spec_items");
		if (!(raw instanceof List<?> list) || list.isEmpty()) {
			long itemId = toLong(detail.get("item_id"));
			if (itemId > 0) {
				putSupplierPresaleStock(companyId, itemId, stockByItemId);
			}
			return;
		}
		for (Object o : list) {
			if (!(o instanceof Map<?, ?> rowMap)) {
				continue;
			}
			long supplierItemId = toLong(rowMap.get("item_id"));
			if (supplierItemId > 0) {
				putSupplierPresaleStock(companyId, supplierItemId, stockByItemId);
			}
		}
	}

	private void putSupplierPresaleStock(long companyId, long supplierItemId, Map<Long, Integer> stockByItemId) {
		SupplierItems row = supplierItemsRepository.getByItemIdAndCompany(supplierItemId, companyId);
		if (row != null && row.getPresaleStock() != null) {
			stockByItemId.put(supplierItemId, row.getPresaleStock());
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

	private void mergePresaleStockIntoSpecItems(Map<String, Object> detail, Map<Long, Integer> stockByItemId) {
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

	/** 与列表 {@code GoodsItemsListPresaleMarkerEnricher} 候选顺序对齐（详情节省 supplier_item 分支）。 */
	List<Long> presaleLookupCandidateGoodsIds(Map<String, Object> detail) {
		LinkedHashSet<Long> ordered = new LinkedHashSet<>();
		addPositiveId(ordered, detail.get("goods_id"));
		addPositiveId(ordered, detail.get("item_id"));
		addPositiveId(ordered, detail.get("default_item_id"));
		long itemId = toLong(detail.get("item_id"));
		if (itemId > 0) {
			Items platformSku = itemsRepository.findByItemId(itemId);
			if (platformSku != null && platformSku.getGoodsId() != null && platformSku.getGoodsId() > 0) {
				ordered.add(platformSku.getGoodsId());
			}
		}
		return List.copyOf(ordered);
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

	private static void addPositiveId(Set<Long> target, Object raw) {
		long id = toLong(raw);
		if (id > 0) {
			target.add(id);
		}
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
