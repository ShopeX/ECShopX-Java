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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增权益成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，RightsController.createRights:262）。
 * data 恒 1 键 status（布尔，固定 true；**非 services 商品静默跳过也返回 true**）。
 * 副作用：逐商品 AdminManualRightsAddByItemPortImpl.addRightsByItemId——INSERT rights（consume_type=all 单条：
 * FIX_TIME_RANGE 取商品起止 / FIX_TERM 今天起 fixed_term 天，total_num=1/is_not_limit_num=2/不可预约；
 * every 按 items_rel_type 标签逐条：limit_time 天/标签 num/is_not_limit_num/可预约，标签 company_id 优先），
 * 每条 **REQUIRES_NEW 独立事务**（部分成功后失败不回滚已插入行）；rights_from=管理员手动添加，status=valid。
 * @Activated(routeAlias="order.rights.add")。
 */
@Schema(name = "OrdersRightsCreateSuccessEnvelope")
public class OrdersRightsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增结果（恒 1 键）")
	public OrdersRightsCreateDataDoc data;

	@Schema(name = "OrdersRightsCreateData")
	public static class OrdersRightsCreateDataDoc {

		@Schema(description = "固定布尔 true（含非 services 商品静默跳过）", example = "true")
		public Boolean status;
	}
}