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

package cn.shopex.ecshopx.promotions.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.promotions.service.PromotionProductScopeService.ProductScope;
import java.util.function.Supplier;
import cn.shopex.ecshopx.companys.domain.Companys;
import cn.shopex.ecshopx.companys.mapper.CompanysMapper;
import cn.shopex.ecshopx.promotions.domain.LimitPromotions;
import cn.shopex.ecshopx.promotions.domain.MarketingActivity;
import cn.shopex.ecshopx.promotions.domain.PackagePromotions;
import cn.shopex.ecshopx.promotions.domain.SeckillActivity;
import cn.shopex.ecshopx.promotions.mapper.LimitPromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.MarketingActivityMapper;
import cn.shopex.ecshopx.promotions.mapper.PackagePromotionsMapper;
import cn.shopex.ecshopx.promotions.mapper.SeckillActivityMapper;
import cn.shopex.ecshopx.promotions.util.SeckillShopIdCsvParser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ECX-11450 云店（standard / menu_type=4）：平台与店铺活动在时间、店铺、商品范围均相交时互斥。
 * 不同店铺互不排斥，同店铺来源的活动沿用原有商品及活动类型校验。
 */
@Service
public class StandardPromotionShopMutexService {

	private static final int STANDARD_MENU_TYPE = 4;

	private static final List<String> MARKETING_MUTEX_TYPES =
			List.of("full_discount", "full_minus", "full_gift", "plus_price_buy");

	private final CompanysMapper companysMapper;
	private final MarketingActivityMapper marketingActivityMapper;
	private final SeckillActivityMapper seckillActivityMapper;
	private final LimitPromotionsMapper limitPromotionsMapper;
	private final PackagePromotionsMapper packagePromotionsMapper;
	private final PromotionProductScopeService productScopeService;

	public StandardPromotionShopMutexService(
			CompanysMapper companysMapper,
			MarketingActivityMapper marketingActivityMapper,
			SeckillActivityMapper seckillActivityMapper,
			LimitPromotionsMapper limitPromotionsMapper,
			PackagePromotionsMapper packagePromotionsMapper,
			PromotionProductScopeService productScopeService) {
		this.companysMapper = companysMapper;
		this.marketingActivityMapper = marketingActivityMapper;
		this.seckillActivityMapper = seckillActivityMapper;
		this.limitPromotionsMapper = limitPromotionsMapper;
		this.packagePromotionsMapper = packagePromotionsMapper;
		this.productScopeService = productScopeService;
	}

	public void assertStandardShopMutexIfApplicable(Map<String, Object> params) {
		long companyId = readLong(params.get("company_id"));
		if (!isStandardCompany(companyId)) {
			return;
		}
		if (!supportsLimitedTimeSale(params.get("seckill_type"))) {
			return;
		}
		String marketingType = Objects.toString(params.get("marketing_type"), "").trim();
		if (StringUtils.hasText(marketingType) && !MARKETING_MUTEX_TYPES.contains(marketingType)) {
			return;
		}

		long overlapStart = Math.max(epochSeconds(params.get("start_time")), nowEpoch());
		long overlapEnd = epochSeconds(params.get("end_time"));
		long incomingSourceId = readLong(params.get("source_id"));
		boolean incomingPlatform = incomingSourceId <= 0L;

		long excludeMarketingId = readLongOrZero(params.get("marketing_id"));
		long excludeSeckillId = readLongOrZero(params.get("exclude_seckill_id"));
		if (excludeSeckillId <= 0L) {
			excludeSeckillId = readLongOrZero(params.get("seckill_id"));
		}
		long excludeLimitId = readLongOrZero(params.get("limit_id"));
		long excludePackageId = readLongOrZero(params.get("package_id"));

		PlatformScope incomingScope = resolveIncomingPlatformScope(params, incomingPlatform);

		List<ActivityHit> existing =
				loadOverlappingActivities(
						companyId,
						overlapStart,
						overlapEnd,
						excludeMarketingId,
						excludeSeckillId,
						excludeLimitId,
						excludePackageId);

		ProductScope incomingProducts = productScopeService.incoming(companyId, params);
		if (incomingPlatform) {
			for (ActivityHit hit : existing) {
				if (hit.sourceId <= 0L) {
					continue;
				}
				long shopId = hit.sourceId;
				if ((incomingScope.coversAllShops() || incomingScope.explicitShopIds().contains(shopId))
						&& incomingProducts.intersects(hit.products.get())) {
					throw conflict(shopId, hit);
				}
			}
			return;
		}

		long shopId = incomingSourceId;
		for (ActivityHit hit : existing) {
			if (hit.sourceId <= 0L) {
				if (platformActivityCoversShop(hit, shopId) && incomingProducts.intersects(hit.products.get())) {
					throw conflict(shopId, hit);
				}
			}
		}
	}

	private ResourceException conflict(long shopId, ActivityHit hit) {
		String label = hit.kindLabel + (StringUtils.hasText(hit.name) ? "：" + hit.name : "");
		return new ResourceException("店铺[" + shopId + "]已有活动：" + label);
	}

	private List<ActivityHit> loadOverlappingActivities(
			long companyId,
			long overlapStart,
			long overlapEnd,
			long excludeMarketingId,
			long excludeSeckillId,
			long excludeLimitId,
			long excludePackageId) {
		List<ActivityHit> out = new ArrayList<>();
		int overlapStartInt = (int) Math.min(overlapStart, Integer.MAX_VALUE);
		int overlapEndInt = (int) Math.min(overlapEnd, Integer.MAX_VALUE);

		LambdaQueryWrapper<MarketingActivity> mw = new LambdaQueryWrapper<>();
		mw.eq(MarketingActivity::getCompanyId, companyId)
				.le(MarketingActivity::getStartTime, overlapEndInt)
				.ge(MarketingActivity::getEndTime, overlapStartInt)
				.in(MarketingActivity::getMarketingType, MARKETING_MUTEX_TYPES);
		if (excludeMarketingId > 0L) {
			mw.ne(MarketingActivity::getMarketingId, excludeMarketingId);
		}
		for (MarketingActivity row : marketingActivityMapper.selectList(mw)) {
			out.add(ActivityHit.fromMarketing(row, () -> productScopeService.marketing(companyId, row)));
		}

		LambdaQueryWrapper<SeckillActivity> sw = new LambdaQueryWrapper<>();
		sw.eq(SeckillActivity::getCompanyId, companyId)
				.eq(SeckillActivity::getDisabled, false)
				.eq(SeckillActivity::getSeckillType, "limited_time_sale")
				.le(SeckillActivity::getActivityStartTime, overlapEndInt)
				.ge(SeckillActivity::getActivityEndTime, overlapStartInt);
		if (excludeSeckillId > 0L) {
			sw.ne(SeckillActivity::getSeckillId, excludeSeckillId);
		}
		for (SeckillActivity row : seckillActivityMapper.selectList(sw)) {
			out.add(ActivityHit.fromSeckill(row, () -> productScopeService.seckill(companyId, row)));
		}

		LambdaQueryWrapper<LimitPromotions> lw = new LambdaQueryWrapper<>();
		lw.eq(LimitPromotions::getCompanyId, companyId)
				.le(LimitPromotions::getStartTime, overlapEndInt)
				.ge(LimitPromotions::getEndTime, overlapStartInt);
		if (excludeLimitId > 0L) {
			lw.ne(LimitPromotions::getLimitId, excludeLimitId);
		}
		for (LimitPromotions row : limitPromotionsMapper.selectList(lw)) {
			out.add(ActivityHit.fromLimit(row, () -> productScopeService.limit(companyId, row)));
		}

		LambdaQueryWrapper<PackagePromotions> pw = new LambdaQueryWrapper<>();
		pw.eq(PackagePromotions::getCompanyId, companyId)
				.le(PackagePromotions::getStartTime, overlapEndInt)
				.ge(PackagePromotions::getEndTime, overlapStartInt);
		if (excludePackageId > 0L) {
			pw.ne(PackagePromotions::getPackageId, excludePackageId);
		}
		for (PackagePromotions row : packagePromotionsMapper.selectList(pw)) {
			out.add(ActivityHit.fromPackage(row, () -> productScopeService.packageScope(companyId, row)));
		}
		return out;
	}

	private PlatformScope resolveIncomingPlatformScope(Map<String, Object> params, boolean incomingPlatform) {
		if (!incomingPlatform) {
			return PlatformScope.shopOnly();
		}
		Object useShopObj = params.get("use_shop");
		int useShop = (int) readLongOrZero(useShopObj);
		if (params.containsKey("marketing_type") || params.containsKey("use_shop")) {
			if (useShop == 0) {
				return PlatformScope.allShops();
			}
			Set<Long> ids = new LinkedHashSet<>(readLongList(params.get("shop_ids")));
			ids.remove(0L);
			return PlatformScope.explicit(ids);
		}
		List<Long> fromCsv =
				SeckillShopIdCsvParser.parsePositiveShopIdsFromCsv(
						Objects.toString(params.get("distributor_id"), "").trim());
		if (!fromCsv.isEmpty()) {
			return PlatformScope.explicit(new LinkedHashSet<>(fromCsv));
		}
		List<Long> shopIds = readLongList(params.get("shop_ids"));
		if (!shopIds.isEmpty()) {
			Set<Long> ids = new LinkedHashSet<>(shopIds);
			ids.remove(0L);
			if (!ids.isEmpty()) {
				return PlatformScope.explicit(ids);
			}
		}
		return PlatformScope.allShops();
	}

	private static boolean platformActivityCoversShop(ActivityHit hit, long shopId) {
		if (hit.sourceId > 0L) {
			return false;
		}
		return switch (hit.kind) {
			case MARKETING -> {
				int useShop = hit.useShop != null ? hit.useShop : 0;
				if (useShop == 0) {
					yield true;
				}
				yield hit.parsedShopIds.contains(shopId);
			}
			case SECKILL -> hit.parsedDistributorIds.isEmpty() || hit.parsedDistributorIds.contains(shopId);
			case LIMIT, PACKAGE -> true;
		};
	}

	public boolean shouldCheckLimitedTimeSale(Map<String, Object> params, SeckillActivity activity) {
		long companyId = readLong(params.get("company_id"));
		if (!"limited_time_sale".equals(activity.getSeckillType()) || !isStandardCompany(companyId)) {
			return true;
		}
		long incomingSource = readLong(params.get("source_id"));
		long existingSource = activity.getSourceId() == null ? 0L : activity.getSourceId();
		if (incomingSource > 0 && existingSource > 0) {
			return incomingSource == existingSource;
		}
		if (incomingSource <= 0 && existingSource > 0) {
			PlatformScope scope = resolveIncomingPlatformScope(params, true);
			return scope.coversAllShops() || scope.explicitShopIds().contains(existingSource);
		}
		if (incomingSource > 0) {
			return platformActivityCoversShop(ActivityHit.fromSeckill(activity, null), incomingSource);
		}
		return true;
	}

	private boolean isStandardCompany(long companyId) {
		if (companyId <= 0L) {
			return false;
		}
		Companys c = companysMapper.selectById(companyId);
		return c != null && c.getMenuType() != null && c.getMenuType() == STANDARD_MENU_TYPE;
	}

	private static boolean supportsLimitedTimeSale(Object rawType) {
		if (rawType instanceof Iterable<?> types) {
			for (Object type : types) {
				if ("limited_time_sale".equals(Objects.toString(type, "").trim())) {
					return true;
				}
			}
			return false;
		}
		String type = Objects.toString(rawType, "").trim();
		return !StringUtils.hasText(type) || "limited_time_sale".equals(type);
	}

	private enum ActivityKind {
		MARKETING,
		SECKILL,
		LIMIT,
		PACKAGE
	}

	private record PlatformScope(boolean coversAllShops, Set<Long> explicitShopIds) {
		static PlatformScope allShops() {
			return new PlatformScope(true, Set.of());
		}

		static PlatformScope explicit(Set<Long> ids) {
			return new PlatformScope(false, Set.copyOf(ids));
		}

		static PlatformScope shopOnly() {
			return new PlatformScope(false, Set.of());
		}
	}

	private static final class ActivityHit {
		final Supplier<ProductScope> products;
		final ActivityKind kind;
		final String kindLabel;
		final String name;
		final long sourceId;
		final Integer useShop;
		final Set<Long> parsedShopIds;
		final Set<Long> parsedDistributorIds;

		private ActivityHit(
				ActivityKind kind,
				String kindLabel,
				String name,
				long sourceId,
				Integer useShop,
				Set<Long> parsedShopIds,
				Set<Long> parsedDistributorIds, Supplier<ProductScope> products) {
			this.products = products;
			this.kind = kind;
			this.kindLabel = kindLabel;
			this.name = name != null ? name : "";
			this.sourceId = sourceId;
			this.useShop = useShop;
			this.parsedShopIds = parsedShopIds != null ? parsedShopIds : Set.of();
			this.parsedDistributorIds = parsedDistributorIds != null ? parsedDistributorIds : Set.of();
		}

		static ActivityHit fromMarketing(MarketingActivity e, Supplier<ProductScope> products) {
			long sid = e.getSourceId() != null ? e.getSourceId() : 0L;
			return new ActivityHit(
					ActivityKind.MARKETING,
					promotionTagLabel(e.getMarketingType()),
					e.getMarketingName(),
					sid,
					e.getUseShop(),
					parseShopIdsColumn(e.getShopIds()),
					Set.of(), products);
		}

		static ActivityHit fromSeckill(SeckillActivity e, Supplier<ProductScope> products) {
			long sid = e.getSourceId() != null ? e.getSourceId() : 0L;
			return new ActivityHit(
					ActivityKind.SECKILL,
					"限时特惠",
					e.getActivityName(),
					sid,
					null,
					Set.of(),
					new LinkedHashSet<>(
							SeckillShopIdCsvParser.parsePositiveShopIdsFromCsv(
									Objects.toString(e.getDistributorId(), ""))), products);
		}

		static ActivityHit fromLimit(LimitPromotions e, Supplier<ProductScope> products) {
			long sid = e.getSourceId() != null ? e.getSourceId() : 0L;
			return new ActivityHit(ActivityKind.LIMIT, "商品限购", e.getLimitName(), sid, null, Set.of(), Set.of(), products);
		}

		static ActivityHit fromPackage(PackagePromotions e, Supplier<ProductScope> products) {
			long sid = e.getSourceId() != null ? e.getSourceId() : 0L;
			return new ActivityHit(
					ActivityKind.PACKAGE, "组合购", e.getPackageName(), sid, null, Set.of(), Set.of(), products);
		}
	}

	private static String promotionTagLabel(String marketingType) {
		if (marketingType == null) {
			return "营销活动";
		}
		return switch (marketingType) {
			case "full_discount" -> "满折";
			case "full_minus" -> "满减";
			case "full_gift" -> "满赠";
			case "plus_price_buy" -> "加价购";
			default -> "营销活动";
		};
	}

	private static Set<Long> parseShopIdsColumn(String raw) {
		if (!StringUtils.hasText(raw) || "all".equalsIgnoreCase(raw.trim())) {
			return Set.of();
		}
		String s = raw.trim();
		List<Long> ids = new ArrayList<>();
		if (s.startsWith("[") && s.endsWith("]")) {
			s = s.substring(1, s.length() - 1);
		}
		for (String p : s.split(",")) {
			if (!StringUtils.hasText(p)) {
				continue;
			}
			String t = p.trim().replace("\"", "");
			if (!StringUtils.hasText(t) || "0".equals(t)) {
				continue;
			}
			try {
				long v = Long.parseLong(t);
				if (v > 0L) {
					ids.add(v);
				}
			} catch (NumberFormatException ignored) {
			}
		}
		return new LinkedHashSet<>(ids);
	}

	private static long nowEpoch() {
		return System.currentTimeMillis() / 1000L;
	}

	private static long epochSeconds(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(v).trim());
	}

	private static long readLong(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(String.valueOf(v).trim());
	}

	private static long readLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			String s = String.valueOf(v).trim();
			if (!StringUtils.hasText(s)) {
				return 0L;
			}
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static List<Long> readLongList(Object v) {
		if (!(v instanceof List<?> l)) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (Object o : l) {
			if (o instanceof Number n) {
				out.add(n.longValue());
			} else if (o != null && StringUtils.hasText(o.toString())) {
				try {
					out.add(Long.parseLong(o.toString().trim()));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return out;
	}
}
