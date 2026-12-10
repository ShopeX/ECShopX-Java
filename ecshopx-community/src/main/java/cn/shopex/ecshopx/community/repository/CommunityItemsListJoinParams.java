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

package cn.shopex.ecshopx.community.repository;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CommunityItemsListJoinParams {

	long companyId;
	int distributorId;
	List<Integer> distributorIds;

	String itemNameContains;
	List<Long> itemIdOrDefaultIds;

	String auditStatus;
	String approveStatus;
	Integer brandId;

	boolean useActivityJoin;
	boolean applyActivityTimeWindow;
	Long activityIdEq;

	Long goodsIdEq;

	/** 云店选品：门店 id，与总部池 goods 在 {@code distribution_distributor_items} 的关联。 */
	Integer standardStoreDistributorId;

	int nowEpochSec;
}
