/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.service.wxapp;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartCompanyProductModelReader;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.DistributorItemsDetailMergeService;
import cn.shopex.ecshopx.goods.service.items.ItemLogisticsStoreEnricher;
import cn.shopex.ecshopx.goods.service.items.OnlineRuleInventoryService;
import cn.shopex.ecshopx.goods.service.items.PlatformItemsDetailCoreService;
import cn.shopex.ecshopx.goods.service.items.SupplierItemsDetailCoreService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.promotions.service.SkuValidMarketingActivityService;
import cn.shopex.ecshopx.supplier.domain.SupplierItems;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class WxappGoodsItemsDetailOrchestratorService {

	private final MemberAccountService memberAccountService;
	private final ItemsRepository itemsRepository;
	private final SupplierItemsRepository supplierItemsRepository;
	private final WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService;
	private final PlatformItemsDetailCoreService platformItemsDetailCoreService;
	private final SupplierItemsDetailCoreService supplierItemsDetailCoreService;
	private final DistributorItemsDetailMergeService distributorItemsDetailMergeService;
	private final OperatorCartCompanyProductModelReader operatorCartCompanyProductModelReader;
	private final WxappGoodsItemsDetailActivityMergeService wxappGoodsItemsDetailActivityMergeService;
	private final WxappGoodsItemsDetailNormalBranchService wxappGoodsItemsDetailNormalBranchService;
	private final WxappGoodsItemsDetailPostEnrichmentService wxappGoodsItemsDetailPostEnrichmentService;
	private final SkuValidMarketingActivityService skuValidMarketingActivityService;
	private final ObjectMapper objectMapper;
	private final ItemLogisticsStoreEnricher itemLogisticsStoreEnricher;
	private final OnlineRuleInventoryService onlineRuleInventoryService;
	private final LangueProperties langueProperties;
	private final WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher;
	private final cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService goodsExtConfigService;
	private final cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdFrontService goodsDetailAdFrontService;
	private final cn.shopex.ecshopx.goods.service.items.GoodsItemsListEnrichmentService goodsItemsListEnrichmentService;

	public WxappGoodsItemsDetailOrchestratorService(MemberAccountService memberAccountService, ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository, WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService,
			PlatformItemsDetailCoreService platformItemsDetailCoreService, SupplierItemsDetailCoreService supplierItemsDetailCoreService,
			DistributorItemsDetailMergeService distributorItemsDetailMergeService,
			OperatorCartCompanyProductModelReader operatorCartCompanyProductModelReader,
			WxappGoodsItemsDetailActivityMergeService wxappGoodsItemsDetailActivityMergeService,
			WxappGoodsItemsDetailNormalBranchService wxappGoodsItemsDetailNormalBranchService,
			WxappGoodsItemsDetailPostEnrichmentService wxappGoodsItemsDetailPostEnrichmentService,
			SkuValidMarketingActivityService skuValidMarketingActivityService, ObjectMapper objectMapper,
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher,
			OnlineRuleInventoryService onlineRuleInventoryService,
			LangueProperties langueProperties,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher) {
		this(
				memberAccountService,
				itemsRepository,
				supplierItemsRepository,
				wxappGoodsItemsDetailPromotionActivityService,
				platformItemsDetailCoreService,
				supplierItemsDetailCoreService,
				distributorItemsDetailMergeService,
				operatorCartCompanyProductModelReader,
				wxappGoodsItemsDetailActivityMergeService,
				wxappGoodsItemsDetailNormalBranchService,
				wxappGoodsItemsDetailPostEnrichmentService,
				skuValidMarketingActivityService,
				objectMapper,
				itemLogisticsStoreEnricher,
				onlineRuleInventoryService,
				langueProperties,
				wxappGoodsPresaleEnricher,
				null);
	}

	public WxappGoodsItemsDetailOrchestratorService(MemberAccountService memberAccountService, ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository, WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService,
			PlatformItemsDetailCoreService platformItemsDetailCoreService, SupplierItemsDetailCoreService supplierItemsDetailCoreService,
			DistributorItemsDetailMergeService distributorItemsDetailMergeService,
			OperatorCartCompanyProductModelReader operatorCartCompanyProductModelReader,
			WxappGoodsItemsDetailActivityMergeService wxappGoodsItemsDetailActivityMergeService,
			WxappGoodsItemsDetailNormalBranchService wxappGoodsItemsDetailNormalBranchService,
			WxappGoodsItemsDetailPostEnrichmentService wxappGoodsItemsDetailPostEnrichmentService,
			SkuValidMarketingActivityService skuValidMarketingActivityService, ObjectMapper objectMapper,
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher,
			OnlineRuleInventoryService onlineRuleInventoryService,
			LangueProperties langueProperties,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher,
			cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService goodsExtConfigService) {
		this(
				memberAccountService,
				itemsRepository,
				supplierItemsRepository,
				wxappGoodsItemsDetailPromotionActivityService,
				platformItemsDetailCoreService,
				supplierItemsDetailCoreService,
				distributorItemsDetailMergeService,
				operatorCartCompanyProductModelReader,
				wxappGoodsItemsDetailActivityMergeService,
				wxappGoodsItemsDetailNormalBranchService,
				wxappGoodsItemsDetailPostEnrichmentService,
				skuValidMarketingActivityService,
				objectMapper,
				itemLogisticsStoreEnricher,
				onlineRuleInventoryService,
				langueProperties,
				wxappGoodsPresaleEnricher,
				goodsExtConfigService,
				null);
	}

	public WxappGoodsItemsDetailOrchestratorService(MemberAccountService memberAccountService, ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository, WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService,
			PlatformItemsDetailCoreService platformItemsDetailCoreService, SupplierItemsDetailCoreService supplierItemsDetailCoreService,
			DistributorItemsDetailMergeService distributorItemsDetailMergeService,
			OperatorCartCompanyProductModelReader operatorCartCompanyProductModelReader,
			WxappGoodsItemsDetailActivityMergeService wxappGoodsItemsDetailActivityMergeService,
			WxappGoodsItemsDetailNormalBranchService wxappGoodsItemsDetailNormalBranchService,
			WxappGoodsItemsDetailPostEnrichmentService wxappGoodsItemsDetailPostEnrichmentService,
			SkuValidMarketingActivityService skuValidMarketingActivityService, ObjectMapper objectMapper,
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher,
			OnlineRuleInventoryService onlineRuleInventoryService,
			LangueProperties langueProperties,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher,
			cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService goodsExtConfigService,
			cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdFrontService goodsDetailAdFrontService) {
		this(
				memberAccountService,
				itemsRepository,
				supplierItemsRepository,
				wxappGoodsItemsDetailPromotionActivityService,
				platformItemsDetailCoreService,
				supplierItemsDetailCoreService,
				distributorItemsDetailMergeService,
				operatorCartCompanyProductModelReader,
				wxappGoodsItemsDetailActivityMergeService,
				wxappGoodsItemsDetailNormalBranchService,
				wxappGoodsItemsDetailPostEnrichmentService,
				skuValidMarketingActivityService,
				objectMapper,
				itemLogisticsStoreEnricher,
				onlineRuleInventoryService,
				langueProperties,
				wxappGoodsPresaleEnricher,
				goodsExtConfigService,
				goodsDetailAdFrontService,
				null);
	}

	@org.springframework.beans.factory.annotation.Autowired
	public WxappGoodsItemsDetailOrchestratorService(MemberAccountService memberAccountService, ItemsRepository itemsRepository,
			SupplierItemsRepository supplierItemsRepository, WxappGoodsItemsDetailPromotionActivityService wxappGoodsItemsDetailPromotionActivityService,
			PlatformItemsDetailCoreService platformItemsDetailCoreService, SupplierItemsDetailCoreService supplierItemsDetailCoreService,
			DistributorItemsDetailMergeService distributorItemsDetailMergeService,
			OperatorCartCompanyProductModelReader operatorCartCompanyProductModelReader,
			WxappGoodsItemsDetailActivityMergeService wxappGoodsItemsDetailActivityMergeService,
			WxappGoodsItemsDetailNormalBranchService wxappGoodsItemsDetailNormalBranchService,
			WxappGoodsItemsDetailPostEnrichmentService wxappGoodsItemsDetailPostEnrichmentService,
			SkuValidMarketingActivityService skuValidMarketingActivityService, ObjectMapper objectMapper,
			ItemLogisticsStoreEnricher itemLogisticsStoreEnricher,
			OnlineRuleInventoryService onlineRuleInventoryService,
			LangueProperties langueProperties,
			WxappGoodsPresaleEnricher wxappGoodsPresaleEnricher,
			cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService goodsExtConfigService,
			cn.shopex.ecshopx.goods.service.detailad.GoodsDetailAdFrontService goodsDetailAdFrontService,
			@org.springframework.beans.factory.annotation.Autowired(required = false)
					cn.shopex.ecshopx.goods.service.items.GoodsItemsListEnrichmentService goodsItemsListEnrichmentService) {
		this.memberAccountService = memberAccountService;
		this.itemsRepository = itemsRepository;
		this.supplierItemsRepository = supplierItemsRepository;
		this.wxappGoodsItemsDetailPromotionActivityService = wxappGoodsItemsDetailPromotionActivityService;
		this.platformItemsDetailCoreService = platformItemsDetailCoreService;
		this.supplierItemsDetailCoreService = supplierItemsDetailCoreService;
		this.distributorItemsDetailMergeService = distributorItemsDetailMergeService;
		this.operatorCartCompanyProductModelReader = operatorCartCompanyProductModelReader;
		this.wxappGoodsItemsDetailActivityMergeService = wxappGoodsItemsDetailActivityMergeService;
		this.wxappGoodsItemsDetailNormalBranchService = wxappGoodsItemsDetailNormalBranchService;
		this.wxappGoodsItemsDetailPostEnrichmentService = wxappGoodsItemsDetailPostEnrichmentService;
		this.skuValidMarketingActivityService = skuValidMarketingActivityService;
		this.objectMapper = objectMapper;
		this.itemLogisticsStoreEnricher = itemLogisticsStoreEnricher;
		this.onlineRuleInventoryService = onlineRuleInventoryService;
		this.langueProperties = langueProperties;
		this.wxappGoodsPresaleEnricher = wxappGoodsPresaleEnricher;
		this.goodsExtConfigService = goodsExtConfigService;
		this.goodsDetailAdFrontService = goodsDetailAdFrontService;
		this.goodsItemsListEnrichmentService = goodsItemsListEnrichmentService;
	}

	/**
	 * C 端详情路径非数字段按 {@code url_key}（存储于 {@code goods_ext_config}）解析平台自营默认 SKU {@code item_id}。
	 *
	 * <p>供应商预览（{@code view_mode=preview}）无 {@code url_key}；非法格式、保留词、未命中统一抛出 422「商品不存在或下架」。
	 */
	public long resolveItemIdByUrlKeyOrThrow(long companyId, String rawSlug, String viewMode) {
		if ("preview".equalsIgnoreCase(viewMode)) {
			throw new ResourceException("商品不存在或下架");
		}
		String normalized =
				cn.shopex.ecshopx.goods.service.items.ItemsUrlKeyValidator.normalizeForLookupOrNull(rawSlug);
		if (normalized == null || goodsExtConfigService == null) {
			throw new ResourceException("商品不存在或下架");
		}
		Long goodsId = goodsExtConfigService.findGoodsIdByUrlKey(companyId, normalized);
		if (goodsId == null || goodsId < 1L) {
			throw new ResourceException("商品不存在或下架");
		}
		Items defaultSku = itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(goodsId, companyId);
		if (defaultSku == null || defaultSku.getItemId() == null || defaultSku.getItemId() < 1L) {
			throw new ResourceException("商品不存在或下架");
		}
		return defaultSku.getItemId();
	}

	public Map<String, Object> execute(HttpServletRequest request, long pathItemId, long companyId, long userId, String authorizerAppId, String viewMode,
			Long goodsId, long distributorId, boolean needTdk) {
		boolean preview = "preview".equalsIgnoreCase(viewMode);
		long effectiveItemId;
		if (goodsId != null && goodsId > 0) {
			if (preview) {
				SupplierItems si = supplierItemsRepository.findApprovedDefaultByCompanyAndGoodsId(companyId, goodsId);
				if (si == null || si.getItemId() == null) {
					throw new ResourceException("商品不存在或下架");
				}
				effectiveItemId = si.getItemId();
			} else {
				Items it = itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(goodsId, companyId);
				if (it == null || it.getItemId() == null) {
					throw new ResourceException("商品不存在或下架");
				}
				effectiveItemId = it.getItemId();
			}
		} else {
			if (preview) {
				SupplierItems si = supplierItemsRepository.getByItemIdAndCompany(pathItemId, companyId);
				if (si == null || !"approved".equals(si.getAuditStatus())) {
					throw new ResourceException("商品不存在或下架");
				}
				effectiveItemId = si.getItemId();
			} else {
				Items it = itemsRepository.getByItemIdAndCompany(pathItemId, companyId);
				if (it == null || !"approved".equals(it.getAuditStatus())) {
					throw new ResourceException("商品不存在或下架");
				}
				effectiveItemId = it.getItemId();
			}
		}
		if (effectiveItemId < 1L) {
			throw new ResourceException("商品不存在或下架");
		}
		Map<String, Object> promotionActivityData =
				wxappGoodsItemsDetailPromotionActivityService.getCurrentActivityByItemId(
						companyId, effectiveItemId, distributorId, userId);
		List<Long> limitItemIds = deriveLimitItemIds(promotionActivityData);
		if (!limitItemIds.isEmpty() && !limitItemIds.contains(effectiveItemId)) {
			effectiveItemId = limitItemIds.get(0);
		}
		List<Long> limitItemIdsForDetail = limitItemIds.isEmpty() ? List.of() : List.copyOf(limitItemIds);
		String productModel = operatorCartCompanyProductModelReader.getProductModel(companyId);
		Map<String, Object> result;
		if (distributorId > 0) {
			result = distributorItemsDetailMergeService.merge(companyId, effectiveItemId, distributorId, authorizerAppId, productModel, limitItemIdsForDetail);
			if (isInvalidDetail(result)) {
				return Map.of("item_id", 0L);
			}
		} else if (preview) {
			result = supplierItemsDetailCoreService.build(companyId, effectiveItemId, authorizerAppId, limitItemIdsForDetail);
		} else {
			result = platformItemsDetailCoreService.build(companyId, effectiveItemId, authorizerAppId, limitItemIdsForDetail);
		}
		if (isInvalidDetail(result)) {
			return Map.of("item_id", 0L);
		}
		tryParseIntroJson(result);
		if (isInvalidDetail(result)) {
			return Map.of("item_id", 0L);
		}
		Object groupMinBaselineStore = result.containsKey("item_total_store") && result.get("item_total_store") != null
				? result.get("item_total_store")
				: result.get("store");
		String activityType = promotionActivityData == null ? "" : String.valueOf(promotionActivityData.get("activity_type"));
		boolean activityBranch =
				promotionActivityData != null && ("limited_time_sale".equals(activityType) || "seckill".equals(activityType) || "group".equals(activityType));
		if (activityBranch) {
			wxappGoodsItemsDetailActivityMergeService.applyActivityBranchToDetail(result, promotionActivityData, effectiveItemId, companyId, userId,
					distributorId, skuValidMarketingActivityService);
		} else {
			String acceptLanguage = RequestLangTag.current(langueProperties);
			wxappGoodsItemsDetailNormalBranchService.applyNormalBranchToDetail(result, companyId, userId, distributorId, acceptLanguage);
		}
		long gradeId = resolveGradeId(request, userId, companyId);
		wxappGoodsItemsDetailPostEnrichmentService.runPostSteps16Through28(result, companyId, userId, distributorId, gradeId, needTdk, promotionActivityData,
				effectiveItemId, groupMinBaselineStore, request);
		boolean shopScreen = ItemLogisticsStoreEnricher.isShopScreenParam(request.getParameter("isShopScreen"));
		if (!preview) {
			itemLogisticsStoreEnricher.enrichDetailForWxapp(companyId, distributorId, result, shopScreen);
		}
		// ECX-11482：与价库存小接口一致——standard 且非大屏/非活动跳过时走线上规则合并
		if ("standard".equals(productModel)
				&& !shopScreen
				&& !isActivitySkipType(activityType)) {
			onlineRuleInventoryService.applyMergedSellableToDetail(
					result, companyId, distributorId, effectiveItemId);
		}
		stripIsTotalStore(result);
		wxappGoodsPresaleEnricher.enrichDetail(companyId, result);
		if (!preview && goodsItemsListEnrichmentService != null) {
			goodsItemsListEnrichmentService.enrichFrontDetailTagList(
					companyId, result, resolveDetailCountryCode(request));
		}
		// 商品详情广告：允许多条，按 sort DESC、id DESC 全部返回，前端按 position 分组展示
		result.put(
				"detail_ads",
				goodsDetailAdFrontService == null
						? List.of()
						: goodsDetailAdFrontService.listForDetail(
								companyId, parseLongValue(result.get("goods_id")), effectiveItemId));
		return result;
	}

	private String resolveDetailCountryCode(HttpServletRequest request) {
		if (request != null) {
			String q = request.getParameter("country_code");
			if (StringUtils.hasText(q)) {
				return q.trim();
			}
		}
		String resolved = RequestLangTag.current(langueProperties);
		return StringUtils.hasText(resolved) ? resolved : "zh-CN";
	}

	private List<Long> deriveLimitItemIds(Map<String, Object> promotionActivityData) {
		if (promotionActivityData == null) {
			return List.of();
		}
		if ("limited_buy".equals(String.valueOf(promotionActivityData.get("activity_type")))) {
			return List.of();
		}
		Object listObj = promotionActivityData.get("list");
		if (!(listObj instanceof Map<?, ?> lm)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (Object v : lm.values()) {
			if (v instanceof Map<?, ?> row) {
				Object iid = row.get("item_id");
				if (iid instanceof Number n) {
					out.add(n.longValue());
				}
			}
		}
		return out;
	}

	private void tryParseIntroJson(Map<String, Object> result) {
		Object intro = result.get("intro");
		if (intro instanceof Map || intro instanceof List) {
			return;
		}
		if (intro == null || !StringUtils.hasText(intro.toString())) {
			return;
		}
		try {
			Object parsed = objectMapper.readValue(intro.toString(), Object.class);
			if (parsed instanceof Map || parsed instanceof List) {
				result.put("intro", parsed);
			}
		} catch (Exception ignored) {
		}
	}

	private static boolean isInvalidDetail(Map<String, Object> r) {
		if (r == null || r.isEmpty()) {
			return true;
		}
		Object id = r.get("item_id");
		if (id == null) {
			return true;
		}
		long v;
		if (id instanceof Number n) {
			v = n.longValue();
		} else {
			try {
				v = Long.parseLong(id.toString().trim());
			} catch (NumberFormatException e) {
				return true;
			}
		}
		return v < 1L;
	}

	/** 活动/拼团/秒杀跳过分支（与 ItemLogisticsStoreEnricher / 价库存小接口一致） */
	private static boolean isActivitySkipType(String activityType) {
		return "group".equals(activityType) || "single_group".equals(activityType) || "seckill".equals(activityType);
	}

	private static Long parseLongValue(Object value) {
		if (value instanceof Number n) {
			return n.longValue();
		}
		if (value != null && StringUtils.hasText(value.toString())) {
			try {
				return Long.parseLong(value.toString().trim());
			} catch (NumberFormatException ignored) {
				return null;
			}
		}
		return null;
	}

	/** C 端详情与列表一致：响应不返回 is_total_store（库字段仍保留）。 */
	private static void stripIsTotalStore(Map<String, Object> detail) {
		if (detail == null || detail.isEmpty()) {
			return;
		}
		detail.remove("is_total_store");
		Object specRaw = detail.get("spec_items");
		if (!(specRaw instanceof List<?> list)) {
			return;
		}
		for (Object o : list) {
			if (o instanceof Map<?, ?> rm) {
				@SuppressWarnings("unchecked")
				Map<String, Object> row = (Map<String, Object>) rm;
				row.remove("is_total_store");
			}
		}
	}

	private long resolveGradeId(HttpServletRequest request, long userId, long companyId) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawClaims instanceof Map<?, ?> m) {
			Object g = m.get("grade_id");
			if (g instanceof Number n && n.longValue() > 0L) {
				return n.longValue();
			}
			if (g != null && StringUtils.hasText(g.toString())) {
				try {
					long v = Long.parseLong(g.toString().trim());
					if (v > 0L) {
						return v;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		if (userId > 0L) {
			Map<String, Object> info = memberAccountService.getMemberInfo(userId, companyId);
			Object g = info.get("grade_id");
			if (g instanceof Number n && n.longValue() > 0L) {
				return n.longValue();
			}
			if (g != null && StringUtils.hasText(g.toString())) {
				try {
					long v = Long.parseLong(g.toString().trim());
					if (v > 0L) {
						return v;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return 0L;
	}
}
