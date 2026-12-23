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
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.mapper.pcdecoration.GoodsPcDecorationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

@Repository
public class GoodsPcDecorationRepository {

	private final GoodsPcDecorationMapper mapper;

	public GoodsPcDecorationRepository(GoodsPcDecorationMapper mapper) {
		this.mapper = mapper;
	}

	public GoodsPcDecoration findByKey(long companyId, long goodsId, long distributorId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return null;
		}
		long distId = Math.max(0L, distributorId);
		LambdaQueryWrapper<GoodsPcDecoration> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPcDecoration::getCompanyId, companyId)
				.eq(GoodsPcDecoration::getGoodsId, goodsId)
				.eq(GoodsPcDecoration::getDistributorId, distId)
				.last("LIMIT 1");
		return mapper.selectOne(w);
	}

	/** 轻量状态查询：仅投影元数据列，不读取 {@code widgets_json} 大字段。 */
	public GoodsPcDecoration findStatusOnly(long companyId, long goodsId, long distributorId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return null;
		}
		long distId = Math.max(0L, distributorId);
		LambdaQueryWrapper<GoodsPcDecoration> w = new LambdaQueryWrapper<>();
		w.select(
						GoodsPcDecoration::getId,
						GoodsPcDecoration::getCompanyId,
						GoodsPcDecoration::getGoodsId,
						GoodsPcDecoration::getDistributorId,
						GoodsPcDecoration::getIsEnabled,
						GoodsPcDecoration::getWidgetCount,
						GoodsPcDecoration::getVersion,
						GoodsPcDecoration::getUpdated)
				.eq(GoodsPcDecoration::getCompanyId, companyId)
				.eq(GoodsPcDecoration::getGoodsId, goodsId)
				.eq(GoodsPcDecoration::getDistributorId, distId)
				.last("LIMIT 1");
		return mapper.selectOne(w);
	}

	public List<Long> listDistributorIdsByGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return List.of();
		}
		LambdaQueryWrapper<GoodsPcDecoration> w = new LambdaQueryWrapper<>();
		w.select(GoodsPcDecoration::getDistributorId)
				.eq(GoodsPcDecoration::getCompanyId, companyId)
				.eq(GoodsPcDecoration::getGoodsId, goodsId);
		List<GoodsPcDecoration> rows = mapper.selectList(w);
		if (rows == null || rows.isEmpty()) {
			return List.of();
		}
		return rows.stream()
				.map(r -> r.getDistributorId() == null ? 0L : r.getDistributorId())
				.distinct()
				.toList();
	}

	/**
	 * 保存或更新 PC 装修配置，支持可选乐观锁版本号 {@code expectedVersion}：
	 * 传入正整数时要求与当前库表 {@code version} 一致，否则抛并发冲突异常；保存成功后返回最新实体状态。
	 */
	public GoodsPcDecoration saveWithOptimisticLock(
			long companyId,
			long goodsId,
			long distributorId,
			int isEnabled,
			String widgetsJson,
			int widgetCount,
			Integer expectedVersion) {
		long distId = Math.max(0L, distributorId);
		int now = (int) Instant.now().getEpochSecond();
		int normalizedEnabled = isEnabled == 0 ? 0 : 1;
		int normalizedCount = Math.max(0, widgetCount);

		GoodsPcDecoration existing = findStatusOnly(companyId, goodsId, distId);
		if (existing == null) {
			GoodsPcDecoration row = new GoodsPcDecoration();
			row.setCompanyId(companyId);
			row.setGoodsId(goodsId);
			row.setDistributorId(distId);
			row.setIsEnabled(normalizedEnabled);
			row.setWidgetsJson(widgetsJson);
			row.setWidgetCount(normalizedCount);
			row.setVersion(1);
			row.setCreated(now);
			row.setUpdated(now);
			try {
				mapper.insert(row);
				return row;
			} catch (DuplicateKeyException ex) {
				throw new ResourceException("PC端装修配置已被其他人创建，请刷新后重试");
			}
		}

		int currentVersion = existing.getVersion() != null ? existing.getVersion() : 1;
		if (expectedVersion != null && expectedVersion > 0 && expectedVersion != currentVersion) {
			throw new ResourceException("PC端装修配置已被其他人修改，请刷新页面后重试");
		}
		int nextVersion = currentVersion + 1;
		LambdaUpdateWrapper<GoodsPcDecoration> u = new LambdaUpdateWrapper<>();
		u.eq(GoodsPcDecoration::getId, existing.getId())
				.eq(GoodsPcDecoration::getCompanyId, companyId)
				.eq(GoodsPcDecoration::getVersion, currentVersion)
				.set(GoodsPcDecoration::getIsEnabled, normalizedEnabled)
				.set(GoodsPcDecoration::getWidgetsJson, widgetsJson)
				.set(GoodsPcDecoration::getWidgetCount, normalizedCount)
				.set(GoodsPcDecoration::getVersion, nextVersion)
				.set(GoodsPcDecoration::getUpdated, now);
		int affected = mapper.update(null, u);
		if (affected == 0) {
			throw new ResourceException("PC端装修配置已被其他人修改，请刷新页面后重试");
		}
		existing.setIsEnabled(normalizedEnabled);
		existing.setWidgetsJson(widgetsJson);
		existing.setWidgetCount(normalizedCount);
		existing.setVersion(nextVersion);
		existing.setUpdated(now);
		return existing;
	}

	/** 商品编辑页切换「富文本 / 组件式」时仅翻转已有记录的启用标志，保留草稿 {@code widgets_json}。 */
	public boolean updateEnabledIfPresent(
			long companyId, long goodsId, long distributorId, int isEnabled) {
		if (companyId <= 0L || goodsId <= 0L) {
			return false;
		}
		long distId = Math.max(0L, distributorId);
		int normalizedEnabled = isEnabled == 0 ? 0 : 1;
		int now = (int) Instant.now().getEpochSecond();
		LambdaUpdateWrapper<GoodsPcDecoration> u = new LambdaUpdateWrapper<>();
		u.eq(GoodsPcDecoration::getCompanyId, companyId)
				.eq(GoodsPcDecoration::getGoodsId, goodsId)
				.eq(GoodsPcDecoration::getDistributorId, distId)
				.ne(GoodsPcDecoration::getIsEnabled, normalizedEnabled)
				.set(GoodsPcDecoration::getIsEnabled, normalizedEnabled)
				.set(GoodsPcDecoration::getUpdated, now);
		return mapper.update(null, u) > 0;
	}

	public void deleteByCompanyAndGoodsId(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return;
		}
		LambdaQueryWrapper<GoodsPcDecoration> w = new LambdaQueryWrapper<>();
		w.eq(GoodsPcDecoration::getCompanyId, companyId).eq(GoodsPcDecoration::getGoodsId, goodsId);
		mapper.delete(w);
	}
}
