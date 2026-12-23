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
import cn.shopex.ecshopx.goods.service.pcdecoration.GoodsPcDecorationValidator.ValidatedWidgets;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 管理端商品 PC 端装修领域服务：回显（原始配置 + 只读预览数据分离）、保存、草稿实时预览及商品编辑模式同步。
 */
@Service
public class GoodsPcDecorationAdminService {

	private final GoodsPcDecorationRepository decorationRepository;
	private final ItemsRepository itemsRepository;
	private final GoodsPcDecorationValidator validator;
	private final GoodsPcDecorationEnricher enricher;
	private final GoodsPcDecorationCacheService cacheService;
	private final ObjectMapper objectMapper;

	public GoodsPcDecorationAdminService(
			GoodsPcDecorationRepository decorationRepository,
			ItemsRepository itemsRepository,
			GoodsPcDecorationValidator validator,
			GoodsPcDecorationEnricher enricher,
			GoodsPcDecorationCacheService cacheService,
			ObjectMapper objectMapper) {
		this.decorationRepository = decorationRepository;
		this.itemsRepository = itemsRepository;
		this.validator = validator;
		this.enricher = enricher;
		this.cacheService = cacheService;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> getDecoration(long companyId, long goodsId, long distributorId) {
		if (goodsId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		long defaultItemId = requireGoodsDefaultItemId(companyId, goodsId);
		long distId = Math.max(0L, distributorId);

		GoodsPcDecoration row = decorationRepository.findByKey(companyId, goodsId, distId);
		List<Map<String, Object>> widgets =
				row != null ? parseWidgetsJson(row.getWidgetsJson()) : List.of();
		int widgetCount = widgets.size();
		int isEnabled = row != null && row.getIsEnabled() != null ? row.getIsEnabled() : 1;
		int version = row != null && row.getVersion() != null ? row.getVersion() : 0;
		Integer updated = row != null ? row.getUpdated() : null;

		Map<String, Object> resolved =
				enricher.buildAdminResolvedMap(companyId, goodsId, defaultItemId, widgets);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", goodsId);
		out.put("distributor_id", distId);
		out.put("configured", widgetCount > 0);
		out.put("is_enabled", isEnabled);
		out.put("widget_count", widgetCount);
		out.put("version", version);
		out.put("updated", updated);
		out.put("widgets", widgets);
		out.put("resolved", resolved);
		return out;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> saveDecoration(
			long companyId, long goodsId, long distributorId, Map<String, Object> body) {
		if (goodsId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		requireGoodsDefaultItemId(companyId, goodsId);
		if (body == null) {
			throw new BadRequestException("请求参数不能为空");
		}

		long distId = Math.max(0L, distributorId);
		ValidatedWidgets validated = validator.validateAndNormalize(companyId, body.get("widgets"));
		int isEnabled = parseEnabledDefaultOne(body.get("is_enabled"));
		Integer expectedVersion = parseOptionalPositiveInt(body.get("version"));

		GoodsPcDecoration saved =
				decorationRepository.saveWithOptimisticLock(
						companyId,
						goodsId,
						distId,
						isEnabled,
						validated.json(),
						validated.count(),
						expectedVersion);
		cacheService.evictAfterCommit(companyId, goodsId, distId);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", goodsId);
		out.put("distributor_id", distId);
		out.put("configured", validated.count() > 0);
		out.put("is_enabled", saved.getIsEnabled());
		out.put("widget_count", validated.count());
		out.put("version", saved.getVersion());
		out.put("updated", saved.getUpdated());
		return out;
	}

	/** 未保存草稿实时预览：直接复用 C 端注水引擎返回 View-Ready 渲染列表。 */
	public Map<String, Object> previewDecoration(
			long companyId, long goodsId, Map<String, Object> body) {
		if (goodsId <= 0L) {
			throw new BadRequestException("goods_id 参数无效");
		}
		long defaultItemId = requireGoodsDefaultItemId(companyId, goodsId);
		ValidatedWidgets validated =
				validator.validateAndNormalize(
						companyId, body != null ? body.get("widgets") : List.of());
		List<Map<String, Object>> frontWidgets =
				enricher.buildFrontWidgets(companyId, goodsId, defaultItemId, validated.widgets());
		Map<String, Object> resolved =
				enricher.buildAdminResolvedMap(companyId, goodsId, defaultItemId, validated.widgets());

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("goods_id", goodsId);
		out.put("widgets", frontWidgets);
		out.put("resolved", resolved);
		return out;
	}

	/**
	 * 商品编辑大表单联动：
	 * 1) 若显式传入 {@code pc_decoration} Map，同步校验并落库；
	 * 2) 否则根据 {@code intro} 判断富文本/组件式切换，仅翻转已有记录的 {@code is_enabled}（保留历史挂件草稿）。
	 */
	@Transactional(rollbackFor = Exception.class)
	public void syncOnGoodsSave(
			long companyId, long goodsId, long distributorId, Map<String, Object> params) {
		if (companyId <= 0L || goodsId <= 0L || params == null) {
			return;
		}
		long distId = Math.max(0L, distributorId);
		Object rawPcDec = params.get("pc_decoration");
		if (rawPcDec instanceof Map<?, ?> m) {
			Map<String, Object> body = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : m.entrySet()) {
				if (e.getKey() != null) {
					body.put(e.getKey().toString(), e.getValue());
				}
			}
			ValidatedWidgets validated =
					validator.validateAndNormalize(companyId, body.get("widgets"));
			int isEnabled = parseEnabledDefaultOne(body.get("is_enabled"));
			Integer expectedVersion = parseOptionalPositiveInt(body.get("version"));
			decorationRepository.saveWithOptimisticLock(
					companyId,
					goodsId,
					distId,
					isEnabled,
					validated.json(),
					validated.count(),
					expectedVersion);
			cacheService.evictAfterCommit(companyId, goodsId, distId);
			return;
		}

		if (params.containsKey("intro")) {
			boolean componentMode = isComponentModeIntro(params.get("intro"));
			int targetEnabled = componentMode ? 1 : 0;
			if (decorationRepository.updateEnabledIfPresent(
					companyId, goodsId, distId, targetEnabled)) {
				cacheService.evictAfterCommit(companyId, goodsId, distId);
			}
		}
	}

	@Transactional(rollbackFor = Exception.class)
	public void deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return;
		}
		List<Long> distIds = new ArrayList<>(decorationRepository.listDistributorIdsByGoodsId(companyId, goodsId));
		if (!distIds.contains(0L)) {
			distIds.add(0L);
		}
		decorationRepository.deleteByCompanyAndGoodsId(companyId, goodsId);
		cacheService.evictBatchAfterCommit(companyId, goodsId, distIds);
	}

	private long requireGoodsDefaultItemId(long companyId, long goodsId) {
		List<Items> skus = itemsRepository.listByCompanyIdAndGoodsId(companyId, goodsId, false);
		if (skus != null && !skus.isEmpty()) {
			for (Items s : skus) {
				if (Boolean.TRUE.equals(s.getIsDefault()) && s.getItemId() != null) {
					return s.getItemId();
				}
			}
			Items first = skus.get(0);
			if (first.getDefaultItemId() != null && first.getDefaultItemId() > 0L) {
				return first.getDefaultItemId();
			}
			if (first.getItemId() != null && first.getItemId() > 0L) {
				return first.getItemId();
			}
		}
		Items byItem = itemsRepository.getByItemIdAndCompany(goodsId, companyId);
		if (byItem != null) {
			return byItem.getDefaultItemId() != null && byItem.getDefaultItemId() > 0L
					? byItem.getDefaultItemId()
					: byItem.getItemId();
		}
		throw new ResourceException("商品不存在");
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

	private boolean isComponentModeIntro(Object intro) {
		if (intro instanceof List<?>) {
			return true;
		}
		if (intro instanceof String s) {
			String t = s.trim();
			if (!t.startsWith("[")) {
				return false;
			}
			try {
				JsonNode n = objectMapper.readTree(t);
				return n != null && n.isArray();
			} catch (Exception ignored) {
				return false;
			}
		}
		return false;
	}

	private static int parseEnabledDefaultOne(Object raw) {
		if (raw == null) {
			return 1;
		}
		if (raw instanceof Boolean b) {
			return b ? 1 : 0;
		}
		String s = raw.toString().trim();
		if ("0".equals(s) || "false".equalsIgnoreCase(s)) {
			return 0;
		}
		return 1;
	}

	private static Integer parseOptionalPositiveInt(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			int v = n.intValue();
			return v > 0 ? v : null;
		}
		try {
			int v = Integer.parseInt(raw.toString().trim());
			return v > 0 ? v : null;
		} catch (NumberFormatException ignored) {
			return null;
		}
	}
}
