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

package cn.shopex.ecshopx.goods.service.pcdecoration;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.repository.GoodsPcDecorationRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.items.GoodsExtConfigService;
import cn.shopex.ecshopx.goods.service.items.ItemsUrlKeyValidator;
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationCacheService.CachedSkeleton;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * C 端 PC 商品详情区块配置查询与组装服务：
 * 支持 {@code item_id} 与 {@code url_key} 别名双入口、Redis 骨架缓存防穿透、挂件级故障隔离。
 */
@Service
public class GoodsPcDecorationFrontService {

	private final GoodsPcDecorationRepository decorationRepository;
	private final ItemsRepository itemsRepository;
	private final GoodsExtConfigService goodsExtConfigService;
	private final GoodsPcDecorationCacheService cacheService;
	private final GoodsPcDecorationEnricher enricher;
	private final ObjectMapper objectMapper;

	@Autowired
	public GoodsPcDecorationFrontService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			@Autowired(required = false) GoodsExtConfigService goodsExtConfigService,
			GoodsPcDecorationCacheService cacheService,
			GoodsPcDecorationEnricher enricher,
			ObjectMapper objectMapper) {
		this.decorationRepository = decorationRepository;
		this.itemsRepository = itemsRepository;
		this.goodsExtConfigService = goodsExtConfigService;
		this.cacheService = cacheService;
		this.enricher = enricher;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> getFrontDecoration(
			long companyId,
			String rawItemIdOrSlug,
			Long goodsIdQuery,
			long distributorId) {
		ResolvedTarget target = resolveGoodsTarget(companyId, rawItemIdOrSlug, goodsIdQuery);
		long distId = Math.max(0L, distributorId);

		CachedSkeleton skeleton = loadSkeletonWithFallback(companyId, target.goodsId(), distId);
		if ((skeleton == null || skeleton.empty()) && distId > 0L) {
			skeleton = loadSkeletonWithFallback(companyId, target.goodsId(), 0L);
		}

		if (skeleton == null
				|| skeleton.empty()
				|| !skeleton.enabled()
				|| skeleton.widgets() == null
				|| skeleton.widgets().isEmpty()) {
			return buildDisabledResponse(target);
		}

		List<Map<String, Object>> frontWidgets =
				enricher.buildFrontWidgets(
						companyId,
						target.goodsId(),
						target.defaultItemId(),
						skeleton.widgets());

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", target.goodsId());
		out.put("default_item_id", target.defaultItemId());
		out.put("enabled", true);
		out.put("version", skeleton.version());
		out.put("widgets", frontWidgets);
		return out;
	}

	private CachedSkeleton loadSkeletonWithFallback(
			long companyId, long goodsId, long distributorId) {
		CachedSkeleton cached = cacheService.get(companyId, goodsId, distributorId);
		if (cached != null) {
			return cached;
		}
		GoodsPcDecoration row = decorationRepository.findByKey(companyId, goodsId, distributorId);
		if (row == null) {
			CachedSkeleton sentinel = CachedSkeleton.emptySentinel();
			cacheService.put(companyId, goodsId, distributorId, sentinel);
			return sentinel;
		}
		boolean enabled = row.getIsEnabled() != null && row.getIsEnabled() == 1;
		int version = row.getVersion() != null ? row.getVersion() : 1;
		List<Map<String, Object>> widgets = parseWidgetsJson(row.getWidgetsJson());
		CachedSkeleton loaded = new CachedSkeleton(false, enabled, version, widgets);
		cacheService.put(companyId, goodsId, distributorId, loaded);
		return loaded;
	}

	private ResolvedTarget resolveGoodsTarget(
			long companyId, String rawItemIdOrSlug, Long goodsIdQuery) {
		if (goodsIdQuery != null && goodsIdQuery > 0L) {
			Items defSku = itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(goodsIdQuery, companyId);
			if (defSku != null) {
				long defId =
						defSku.getDefaultItemId() != null && defSku.getDefaultItemId() > 0L
								? defSku.getDefaultItemId()
								: defSku.getItemId();
				return new ResolvedTarget(goodsIdQuery, defId);
			}
			List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsIdQuery, false);
			if (skus != null && !skus.isEmpty()) {
				Items first = skus.get(0);
				long defId =
						first.getDefaultItemId() != null && first.getDefaultItemId() > 0L
								? first.getDefaultItemId()
								: first.getItemId();
				return new ResolvedTarget(goodsIdQuery, defId);
			}
			throw new ResourceException("商品不存在或已下架");
		}

		if (!StringUtils.hasText(rawItemIdOrSlug)) {
			throw new BadRequestException("商品ID不能为空");
		}
		String trimmed = rawItemIdOrSlug.trim();
		if (trimmed.matches("\\d+")) {
			long itemId;
			try {
				itemId = Long.parseLong(trimmed);
			} catch (NumberFormatException ex) {
				throw new BadRequestException("商品ID无效");
			}
			if (itemId <= 0L) {
				throw new BadRequestException("商品ID无效");
			}
			Items item = itemsRepository.getByItemIdAndCompany(itemId, companyId);
			if (item == null) {
				throw new ResourceException("商品不存在或已下架");
			}
			long goodsId =
					item.getGoodsId() != null && item.getGoodsId() > 0L
							? item.getGoodsId()
							: (item.getDefaultItemId() != null && item.getDefaultItemId() > 0L
									? item.getDefaultItemId()
									: itemId);
			long defItemId =
					item.getDefaultItemId() != null && item.getDefaultItemId() > 0L
							? item.getDefaultItemId()
							: itemId;
			return new ResolvedTarget(goodsId, defItemId);
		}

		// 支持商品 URL 别名（url_key）直接请求 PC 端区块装修
		String slug = ItemsUrlKeyValidator.normalizeForLookupOrNull(trimmed);
		if (slug == null || goodsExtConfigService == null) {
			throw new ResourceException("商品不存在或已下架");
		}
		Long resolvedGoodsId = goodsExtConfigService.findGoodsIdByUrlKey(companyId, slug);
		if (resolvedGoodsId == null || resolvedGoodsId <= 0L) {
			throw new ResourceException("商品不存在或已下架");
		}
		Items defSku =
				itemsRepository.findApprovedDefaultSkuByGoodsIdAndCompany(resolvedGoodsId, companyId);
		if (defSku == null) {
			throw new ResourceException("商品不存在或已下架");
		}
		long defItemId =
				defSku.getDefaultItemId() != null && defSku.getDefaultItemId() > 0L
						? defSku.getDefaultItemId()
						: defSku.getItemId();
		return new ResolvedTarget(resolvedGoodsId, defItemId);
	}

	private static Map<String, Object> buildDisabledResponse(ResolvedTarget target) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", target.goodsId());
		out.put("default_item_id", target.defaultItemId());
		out.put("enabled", false);
		out.put("version", 0);
		out.put("widgets", List.of());
		return out;
	}

	private List<Map<String, Object>> parseWidgetsJson(String rawJson) {
		if (!StringUtils.hasText(rawJson)) {
			return List.of();
		}
		try {
			List<Map<String, Object>> list =
					objectMapper.readValue(
							rawJson.trim(), new TypeReference<List<Map<String, Object>>>() {});
			return list != null ? list : List.of();
		} catch (Exception ignored) {
			return List.of();
		}
	}

	private record ResolvedTarget(long goodsId, long defaultItemId) {}
}
