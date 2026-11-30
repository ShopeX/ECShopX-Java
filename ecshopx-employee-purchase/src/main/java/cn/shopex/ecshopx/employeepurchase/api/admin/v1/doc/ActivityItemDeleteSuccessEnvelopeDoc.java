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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除活动商品成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ActivityController:296）。data 恒 1 键 status=true。
 * 幂等：activityId/itemId 非数字 → 直接 status:true；商品不存在 → 不删除仍 status:true。
 * 副作用（@Transactional）：all=1/true 删该 goods 全部 SKU，否则删单 SKU；goods 无剩余 SKU 时删 activity_goods；刷新分类 Redis。
 * @Activated(routeAlias="employeepurchase.activity.items.delete")。
 */
@Schema(name = "ActivityItemDeleteSuccessEnvelope")
public class ActivityItemDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public ActivityItemDeleteDataDoc data;

	@Schema(name = "ActivityItemDeleteData")
	public static class ActivityItemDeleteDataDoc {

		@Schema(description = "固定 true（无匹配也 true）", example = "true")
		public Boolean status;
	}
}