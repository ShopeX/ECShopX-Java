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

package cn.shopex.ecshopx.community.service;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.community.domain.CommunityChiefDistributor;
import cn.shopex.ecshopx.community.dto.CommunityItemsListQuery;
import cn.shopex.ecshopx.community.mapper.CommunityChiefDistributorMapper;
import cn.shopex.ecshopx.distribution.service.DistributorSelfMetaService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * 团长 H5 选品列表查询口径，对齐 Open {@code CommunityActivity@getDisitrbutorItemList}。
 */
@Service
public class CommunityChiefH5ItemsListQueryService {

	private final CommunityChiefDistributorMapper communityChiefDistributorMapper;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	private final DistributorSelfMetaService distributorSelfMetaService;

	public CommunityChiefH5ItemsListQueryService(
			CommunityChiefDistributorMapper communityChiefDistributorMapper,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver,
			DistributorSelfMetaService distributorSelfMetaService) {
		this.communityChiefDistributorMapper = communityChiefDistributorMapper;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
		this.distributorSelfMetaService = distributorSelfMetaService;
	}

	public CommunityItemsListQuery buildChiefItemsListQuery(
			long companyId, long chiefId, Integer distributorIdParam, int page, int pageSize) {
		CommunityChiefDistributor dist =
				communityChiefDistributorMapper.selectOne(
						new LambdaQueryWrapper<CommunityChiefDistributor>()
								.eq(CommunityChiefDistributor::getChiefId, chiefId)
								.last("LIMIT 1"));
		if (dist == null || dist.getDistributorId() == null) {
			throw new ResourceException("当前团长没有配置店铺");
		}
		int boundDistributorId;
		try {
			boundDistributorId = Math.toIntExact(dist.getDistributorId());
		} catch (ArithmeticException e) {
			throw new ResourceException("当前团长没有配置店铺");
		}
		int finalDistributorId = boundDistributorId;
		if (distributorIdParam != null && distributorIdParam > 0) {
			finalDistributorId = distributorIdParam;
		}

		CommunityItemsListQuery.CommunityItemsListQueryBuilder builder =
				CommunityItemsListQuery.builder()
						.companyId(companyId)
						.operatorType("")
						.keywords(null)
						.itemName(null)
						.itemBn(null)
						.barcode(null)
						.approveStatus("onsale")
						.auditStatus("approved")
						.brandIdRaw(null)
						.categoryRaw(null)
						.inActivityParameterPresent(false)
						.inActivity(false)
						.normalizedActivityId(null)
						.page(page)
						.pageSize(pageSize);

		if ("standard".equals(itemsCategoryDistributorIdResolver.resolveProductModel(companyId))) {
			int storeId = finalDistributorId;
			if (storeId <= 0) {
				storeId = parseDistributorSelfId(distributorSelfMetaService.getDistributorSelf(companyId));
			}
			builder.distributorId(0).distributorIds(null);
			if (storeId > 0) {
				builder.standardStoreDistributorId(storeId);
			} else {
				builder.standardStoreDistributorId(null);
			}
		} else {
			builder
					.distributorId(finalDistributorId)
					.distributorIds(null)
					.standardStoreDistributorId(null);
		}
		return builder.build();
	}

	private static int parseDistributorSelfId(Object raw) {
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw == null) {
			return 0;
		}
		try {
			return Integer.parseInt(raw.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}