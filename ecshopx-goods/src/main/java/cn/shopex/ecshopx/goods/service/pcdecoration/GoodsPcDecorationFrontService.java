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
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationCacheService.CachedDecoration;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * C 端 PC 商品详情装修配置查询服务：
 * 支持 {@code item_id} 与 {@code url_key} 别名双入口、店铺无配置自动回退平台、Redis 缓存防穿透；
 * 与 C 端商品详情 {@code intro} 一致，若配置为 JSON 数组/对象则反序列化原样返回，否则原样返回字符串。
 */
@Service
public class GoodsPcDecorationFrontService {

	private final GoodsPcDecorationRepository decorationRepository;
	private final ItemsRepository itemsRepository;
	private final GoodsExtConfigService goodsExtConfigService;
	private final GoodsPcDecorationCacheService cacheService;
	private final ObjectMapper objectMapper;

	@Autowired
	public GoodsPcDecorationFrontService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			@Autowired(required = false) GoodsExtConfigService goodsExtConfigService,
			GoodsPcDecorationCacheService cacheService,
			ObjectMapper objectMapper) {
		this.decorationRepository = decorationRepository;
		this.itemsRepository = itemsRepository;
		this.goodsExtConfigService = goodsExtConfigService;
		this.cacheService = cacheService;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> getFrontDecoration(
			long companyId,
			String rawItemIdOrSlug,
			Long goodsIdQuery,
			long distributorId) {
		ResolvedTarget target = resolveGoodsTarget(companyId, rawItemIdOrSlug, goodsIdQuery);
		long distId = Math.max(0L, distributorId);

		CachedDecoration cached = loadWithFallback(companyId, target.goodsId(), distId);
		if ((cached == null || cached.empty() || !cached.enabled() || !StringUtils.hasText(cached.config()))
				&& distId > 0L) {
			cached = loadWithFallback(companyId, target.goodsId(), 0L);
		}

		if (cached == null
				|| cached.empty()
				|| !cached.enabled()
				|| !StringUtils.hasText(cached.config())) {
			return buildDisabledResponse(target);
		}

		Object decodedConfig = decodeConfigForFront(cached.config());
		if (isEmptyDecodedConfig(decodedConfig)) {
			return buildDisabledResponse(target);
		}

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", target.goodsId());
		out.put("default_item_id", target.defaultItemId());
		out.put("enabled", true);
		out.put("version", cached.version());
		out.put("config", decodedConfig);
		return out;
	}

	private CachedDecoration loadWithFallback(
			long companyId, long goodsId, long distributorId) {
		CachedDecoration cached = cacheService.get(companyId, goodsId, distributorId);
		if (cached != null) {
			return cached;
		}
		GoodsPcDecoration row = decorationRepository.findByKey(companyId, goodsId, distributorId);
		if (row == null) {
			CachedDecoration sentinel = CachedDecoration.emptySentinel();
			cacheService.put(companyId, goodsId, distributorId, sentinel);
			return sentinel;
		}
		boolean enabled = row.getIsEnabled() != null && row.getIsEnabled() == 1;
		int version = row.getVersion() != null ? row.getVersion() : 1;
		String config = row.getWidgetsJson() != null ? row.getWidgetsJson() : "";
		CachedDecoration loaded = new CachedDecoration(false, enabled, version, config);
		cacheService.put(companyId, goodsId, distributorId, loaded);
		return loaded;
	}

	/** 与 C 端商品详情 {@code tryParseIntroJson} 保持一致：合法 JSON 数组/对象直接反序列化原样返回，否则原样返回字符串。 */
	private Object decodeConfigForFront(String rawConfig) {
		if (!StringUtils.hasText(rawConfig)) {
			return "";
		}
		String trimmed = rawConfig.trim();
		if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
			try {
				Object parsed = objectMapper.readValue(trimmed, Object.class);
				if (parsed instanceof List || parsed instanceof Map) {
					return parsed;
				}
			} catch (Exception ignored) {
				// 非 JSON 串按原字符串透传
			}
		}
		return rawConfig;
	}

	private static boolean isEmptyDecodedConfig(Object decoded) {
		if (decoded == null) {
			return true;
		}
		if (decoded instanceof String s) {
			return !StringUtils.hasText(s);
		}
		if (decoded instanceof List<?> list) {
			return list.isEmpty();
		}
		if (decoded instanceof Map<?, ?> map) {
			return map.isEmpty();
		}
		return false;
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
		out.put("config", "");
		return out;
	}

	private record ResolvedTarget(long goodsId, long defaultItemId) {}
}
