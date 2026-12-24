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

package cn.shopex.ecshopx.goods.repository;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsExtConfig;
import cn.shopex.ecshopx.goods.mapper.GoodsExtConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class GoodsExtConfigRepository {

	public record ExtPatch(
			boolean touchUrlKey,
			String urlKey,
			boolean touchItemDescriptions,
			String itemDescriptionsJson,
			boolean touchSharePic,
			String sharePic,
			boolean touchShareTitle,
			String shareTitle,
			boolean touchShareDesc,
			String shareDesc,
			boolean touchSellingPoints,
			String sellingPointsJson) {

		public boolean hasAnyTouch() {
			return touchUrlKey
					|| touchItemDescriptions
					|| touchSharePic
					|| touchShareTitle
					|| touchShareDesc
					|| touchSellingPoints;
		}

		public boolean hasAnyNonEmptyValue() {
			return StringUtils.hasText(urlKey)
					|| StringUtils.hasText(itemDescriptionsJson)
					|| StringUtils.hasText(sharePic)
					|| StringUtils.hasText(shareTitle)
					|| StringUtils.hasText(shareDesc)
					|| StringUtils.hasText(sellingPointsJson);
		}

		public ExtPatch withoutSellingPointsTouch() {
			return new ExtPatch(
					touchUrlKey,
					urlKey,
					touchItemDescriptions,
					itemDescriptionsJson,
					touchSharePic,
					sharePic,
					touchShareTitle,
					shareTitle,
					touchShareDesc,
					shareDesc,
					false,
					null);
		}
	}

	private final GoodsExtConfigMapper mapper;

	public GoodsExtConfigRepository(GoodsExtConfigMapper mapper) {
		this.mapper = mapper;
	}

	public GoodsExtConfig findByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return null;
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsExtConfig::getCompanyId, companyId)
				.eq(GoodsExtConfig::getGoodsId, goodsId)
				.last("LIMIT 1");
		return mapper.selectOne(w);
	}

	/** C 端按 {@code (company_id, url_key)} 反查 {@code goods_id}。 */
	public Long findGoodsIdByCompanyAndUrlKey(long companyId, String urlKey) {
		if (companyId <= 0L || !StringUtils.hasText(urlKey)) {
			return null;
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.select(GoodsExtConfig::getGoodsId)
				.eq(GoodsExtConfig::getCompanyId, companyId)
				.eq(GoodsExtConfig::getUrlKey, urlKey.trim())
				.last("LIMIT 1");
		GoodsExtConfig row = mapper.selectOne(w);
		return row != null ? row.getGoodsId() : null;
	}

	public boolean existsUrlKeyExcludingGoods(long companyId, String urlKey, long excludeGoodsId) {
		if (companyId <= 0L || !StringUtils.hasText(urlKey)) {
			return false;
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.select(GoodsExtConfig::getId)
				.eq(GoodsExtConfig::getCompanyId, companyId)
				.eq(GoodsExtConfig::getUrlKey, urlKey.trim());
		if (excludeGoodsId > 0L) {
			w.ne(GoodsExtConfig::getGoodsId, excludeGoodsId);
		}
		w.last("LIMIT 1");
		return mapper.selectOne(w) != null;
	}

	/** 列表轻量查询：拉 {@code goods_id} 与 {@code selling_points}（默认语文案）。 */
	public Map<Long, String> mapSellingPointsByCompanyAndGoodsIds(long companyId, Collection<Long> goodsIds) {
		if (companyId <= 0L || goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		List<Long> validIds =
				goodsIds.stream().filter(Objects::nonNull).filter(id -> id > 0L).distinct().toList();
		if (validIds.isEmpty()) {
			return Map.of();
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.select(GoodsExtConfig::getGoodsId, GoodsExtConfig::getSellingPoints)
				.eq(GoodsExtConfig::getCompanyId, companyId)
				.in(GoodsExtConfig::getGoodsId, validIds);
		List<GoodsExtConfig> rows = mapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return Map.of();
		}
		Map<Long, String> out = new LinkedHashMap<>();
		for (GoodsExtConfig r : rows) {
			if (r != null && r.getGoodsId() != null && StringUtils.hasText(r.getSellingPoints())) {
				out.put(r.getGoodsId(), r.getSellingPoints());
			}
		}
		return out;
	}

	/** 列表/批量/推荐轻量查询：只拉 {@code goods_id} 与非空 {@code url_key}，不读 {@code item_descriptions} 大字段。 */
	public Map<Long, String> mapUrlKeyByCompanyAndGoodsIds(
			long companyId, Collection<Long> goodsIds) {
		if (companyId <= 0L || goodsIds == null || goodsIds.isEmpty()) {
			return Map.of();
		}
		List<Long> validIds =
				goodsIds.stream().filter(Objects::nonNull).filter(id -> id > 0L).distinct().toList();
		if (validIds.isEmpty()) {
			return Map.of();
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.select(GoodsExtConfig::getGoodsId, GoodsExtConfig::getUrlKey)
				.eq(GoodsExtConfig::getCompanyId, companyId)
				.in(GoodsExtConfig::getGoodsId, validIds)
				.isNotNull(GoodsExtConfig::getUrlKey);
		List<GoodsExtConfig> rows = mapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return Map.of();
		}
		Map<Long, String> out = new LinkedHashMap<>();
		for (GoodsExtConfig r : rows) {
			if (r != null && r.getGoodsId() != null && StringUtils.hasText(r.getUrlKey())) {
				out.put(r.getGoodsId(), r.getUrlKey().trim());
			}
		}
		return out;
	}

	/**
	 * 按 {@code (company_id, goods_id)} 执行三态 upsert：
	 * 已有行则通过 {@link LambdaUpdateWrapper} 精确更新被触达列（支持显式置 {@code NULL}）；
	 * 无行且存在任意非空值时插入新行；并发唯一冲突统一翻译为 {@link ResourceException}。
	 */
	public void upsertPatch(long companyId, long goodsId, ExtPatch patch) {
		if (companyId <= 0L || goodsId <= 0L || patch == null || !patch.hasAnyTouch()) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		GoodsExtConfig existing = findByCompanyAndGoodsId(companyId, goodsId);
		try {
			if (existing != null) {
				LambdaUpdateWrapper<GoodsExtConfig> u = new LambdaUpdateWrapper<>();
				u.eq(GoodsExtConfig::getId, existing.getId()).eq(GoodsExtConfig::getCompanyId, companyId);
				if (patch.touchUrlKey()) {
					u.set(GoodsExtConfig::getUrlKey, patch.urlKey());
				}
				if (patch.touchItemDescriptions()) {
					u.set(GoodsExtConfig::getItemDescriptions, patch.itemDescriptionsJson());
				}
				if (patch.touchSharePic()) {
					u.set(GoodsExtConfig::getSharePic, patch.sharePic());
				}
				if (patch.touchShareTitle()) {
					u.set(GoodsExtConfig::getShareTitle, patch.shareTitle());
				}
				if (patch.touchShareDesc()) {
					u.set(GoodsExtConfig::getShareDesc, patch.shareDesc());
				}
				if (patch.touchSellingPoints()) {
					u.set(GoodsExtConfig::getSellingPoints, patch.sellingPointsJson());
				}
				u.set(GoodsExtConfig::getUpdated, now);
				mapper.update(null, u);
				return;
			}
			if (!patch.hasAnyNonEmptyValue()) {
				return;
			}
			GoodsExtConfig row = new GoodsExtConfig();
			row.setCompanyId(companyId);
			row.setGoodsId(goodsId);
			row.setUrlKey(patch.urlKey());
			row.setItemDescriptions(patch.itemDescriptionsJson());
			row.setSharePic(patch.sharePic());
			row.setShareTitle(patch.shareTitle());
			row.setShareDesc(patch.shareDesc());
			row.setSellingPoints(patch.sellingPointsJson());
			row.setCreated(now);
			row.setUpdated(now);
			mapper.insert(row);
		} catch (DuplicateKeyException ex) {
			if (patch.touchUrlKey() && StringUtils.hasText(patch.urlKey())) {
				throw new ResourceException("商品URL别名已存在: " + patch.urlKey());
			}
			throw new ResourceException("商品扩展配置保存冲突，请重试");
		}
	}

	public void deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return;
		}
		LambdaQueryWrapper<GoodsExtConfig> w = new LambdaQueryWrapper<>();
		w.eq(GoodsExtConfig::getCompanyId, companyId).eq(GoodsExtConfig::getGoodsId, goodsId);
		mapper.delete(w);
	}
}
